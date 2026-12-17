package com.game.classes;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;

/** Persistencia do recorde (high score) usando o Preferences do libGDX. */
public class Functions {

    private static final String PREFS_NAME = "game3t";
    private static final String HIGH_SCORE = "highscore";
    private static final String ARQUIVO_ANTIGO = "pontos.txt";

    public static int readHighScore() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        if (!prefs.contains(HIGH_SCORE)) {
            importarRecordeAntigo(prefs);
        }
        return prefs.getInteger(HIGH_SCORE, 0);
    }

    public static void saveHighScore(int pontos) {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        prefs.putInteger(HIGH_SCORE, pontos);
        prefs.flush();
    }

    /**
     * Migra o recorde da versao antiga, que gravava um String serializado em "pontos.txt".
     * Le o formato direto (sem ObjectInputStream) e, se der certo, renomeia o arquivo para
     * "pontos.txt.migrado" para nao importar de novo.
     */
    private static void importarRecordeAntigo(Preferences prefs) {
        File antigo = new File(ARQUIVO_ANTIGO);
        if (!antigo.isFile()) return;

        int valor = -1;
        try (DataInputStream in = new DataInputStream(new FileInputStream(antigo))) {
            boolean cabecalhoOk = in.readUnsignedShort() == 0xACED   // magic da serializacao Java
                    && in.readUnsignedShort() == 5                    // versao
                    && in.readByte() == 0x74;                         // TC_STRING
            if (cabecalhoOk) {
                valor = Integer.parseInt(in.readUTF().trim());
            }
        } catch (Exception e) {
            valor = -1;
        }

        if (valor >= 0) {
            prefs.putInteger(HIGH_SCORE, valor);
            prefs.flush();
            antigo.renameTo(new File(ARQUIVO_ANTIGO + ".migrado"));
        }
    }
}
