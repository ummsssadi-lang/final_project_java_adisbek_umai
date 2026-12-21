package kg.ecla.album.game;

import javafx.scene.paint.Color;

import java.util.HashMap;
import java.util.Map;

/**
 * Pixel sprites of the two heroes, 16 x 24 pixels each.
 * Umi: long dark hair, thin silver glasses, light blue shirt.
 * Donya: shoulder-length dark hair, round black glasses, white polo.
 */
public final class Characters {

    private Characters() {
    }

    public static final String[] UMI = {
            "....HHHHHHHH....",
            "...HHHhHHHHHH...",
            "..HHHHHHHHHHHH..",
            "..HHHSSSSSSHHH..",
            "..HHSSSSSSSSHH..",
            "..HHGGGSSGGGHH..",
            "..HHGSEGGESGHH..",
            "..HHGGGSSGGGHH..",
            "..HHSSSSSSSSHH..",
            "..HHSSSMMSSSHH..",
            "..HHHSSSSSSHHH..",
            "..HHHBBSSBBHHH..",
            ".HHHBBBBBBBBHHH.",
            ".HHBBBBBBBBBBHH.",
            ".HHBbBBBBBBbBHH.",
            ".HHBbBBBBBBbBHH.",
            "..SBbBBBBBBbBS..",
            "..S.BBBBBBBB.S..",
            "....PPPPPPPP....",
            "....PPPPPPPP....",
            "....PPP..PPP....",
            "....PPP..PPP....",
            "....PPP..PPP....",
            "...FFFF..FFFF...",
    };

    public static final String[] DONYA = {
            "....HHHHHHHH....",
            "...HHHHHHHhHH...",
            "..HHHHHHHHHHHH..",
            "..HHHHHHSSSHHH..",
            "..HHSSSSSSSSHH..",
            "..HKKKKSSKKKKH..",
            "..HKSEKKKKESKH..",
            "..HKKKKSSKKKKH..",
            "..HHSSSSSSSSHH..",
            "..HHSSSMMSSSHH..",
            "..HHHSSSSSSHHH..",
            "..HHWWWSSWWWHH..",
            "..HWWWWwWWWWWH..",
            "..WWWWWWWWWWWW..",
            "..WwWWWWWWWWwW..",
            "..WwWWWWWWWWwW..",
            "..SwWWWWWWWWwS..",
            "..S.WWWWWWWW.S..",
            "....PPPPPPPP....",
            "....PPPPPPPP....",
            "....PPP..PPP....",
            "....PPP..PPP....",
            "....PPP..PPP....",
            "...FFFF..FFFF...",
    };

    /** Colors shared by both sprites. */
    public static final Map<Character, Color> PALETTE = new HashMap<>();

    static {
        PALETTE.put('H', Color.web("#1f1a1c"));   // hair
        PALETTE.put('h', Color.web("#4a3d42"));   // hair shine
        PALETTE.put('S', Color.web("#f2c9a5"));   // skin
        PALETTE.put('E', Color.web("#2a1f1a"));   // eyes
        PALETTE.put('M', Color.web("#c46a6a"));   // mouth
        PALETTE.put('G', Color.web("#c9ced4"));   // Umi's silver glasses
        PALETTE.put('K', Color.web("#111111"));   // Donya's black glasses
        PALETTE.put('B', Color.web("#a9c4ea"));   // light blue shirt
        PALETTE.put('b', Color.web("#86a5d4"));   // shirt shadow
        PALETTE.put('W', Color.web("#f4f4f4"));   // white polo
        PALETTE.put('w', Color.web("#cfcfd8"));   // polo shadow
        PALETTE.put('P', Color.web("#3b3f5c"));   // pants
        PALETTE.put('F', Color.web("#2b2b2b"));   // shoes
    }
}
