package com.chronoquest.data;

import com.google.gson.Gson;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

public class DialogueManager {

    private DialogueData data;

    // Clase interna que mapea la estructura del JSON exacto
    private class DialogueData {
        String[] intro;
        String[] npc_greece;
        String[] npc_industrial;
        String[] npc_future;
    }

    public DialogueManager() {
        loadDialogues();
    }

    public void loadDialogues() {
        try (InputStream is = getClass().getResourceAsStream("/data/dialogues.json")) {
            if (is == null) {
                System.out.println("ERROR: No se encontró /data/dialogues.json");
                return;
            }
            Reader reader = new InputStreamReader(is, "UTF-8"); // UTF-8 para acentos
            Gson gson = new Gson();
            data = gson.fromJson(reader, DialogueData.class);

        } catch (Exception e) {
            System.out.println("Error leyendo JSON de diálogos");
            e.printStackTrace();
        }
    }

    public String[] getIntroDialogues() {
        return data != null ? data.intro : new String[]{"..."};
    }

    public String[] getNPCDialogues(int level) {
        if (data == null) return new String[]{"..."};

        switch (level) {
            case 0: return data.npc_greece;
            case 1: return data.npc_industrial;
            case 2: return data.npc_future;
            default: return new String[]{"Hola."};
        }
    }
}