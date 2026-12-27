package dev.hypen;

public final class SmallCaps {
    private static final String CAPS = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ";

    public static String of(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (char ch : s.toCharArray()) {
            if (ch == 'İ' || ch == 'ı') out.append('ɪ');
            else if (ch >= 'a' && ch <= 'z') out.append(CAPS.charAt(ch - 'a'));
            else if (ch >= 'A' && ch <= 'Z') out.append(CAPS.charAt(ch - 'A'));
            else out.append(Character.toLowerCase(ch));
        }
        return out.toString();
    }
}
