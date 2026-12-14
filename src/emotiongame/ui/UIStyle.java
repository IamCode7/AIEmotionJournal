package emotiongame.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.text.JTextComponent;

// < 게임의 공통 디자인 요소 관리 클래스 >
public final class UIStyle {
    // < 전체 화면 배경색 >
    public static final Color BACKGROUND = new Color(248, 243, 232);
    // < 카드 및 입력창 배경색 >
    public static final Color CARD_BACKGROUND = new Color(255, 253, 247);
    // < 기본 텍스트 색상 >
    public static final Color TEXT = new Color(80, 72, 61);
    // < 보조 텍스트 색상 >
    public static final Color SUBTEXT = new Color(146, 133, 117);
    // < 주요 버튼 배경색 >
    public static final Color PRIMARY = new Color(129, 156, 120);
    // < 주요 버튼 텍스트 색상 >
    public static final Color PRIMARY_TEXT = new Color(32, 53, 31);
    // < 보조 버튼 배경색 >
    public static final Color SECONDARY = new Color(233, 223, 205);
    // < 컴포넌트 테두리 색상 >
    public static final Color BORDER = new Color(221, 210, 191);
    // < 공통 글꼴 이름 >
    public static final String FONT_NAME = "SansSerif";
    // < 제목 글꼴 >
    public static final Font TITLE_FONT = new Font(FONT_NAME, Font.BOLD, 36);
    // < 소제목 글꼴 >
    public static final Font SUBTITLE_FONT = new Font(FONT_NAME, Font.BOLD, 26);
    // < 본문 글꼴 >
    public static final Font BODY_FONT = new Font(FONT_NAME, Font.PLAIN, 21);
    // < 버튼 글꼴 >
    public static final Font BUTTON_FONT = new Font(FONT_NAME, Font.BOLD, 21);
    // < 보조 설명 글꼴 >
    public static final Font SMALL_FONT = new Font(FONT_NAME, Font.PLAIN, 17);

    // < 공통 입력창 디자인 적용 >
    public static void styleTextInput(JTextComponent input) {

        // < 배경색 및 글자색 설정 >
        input.setBackground(CARD_BACKGROUND);
        input.setForeground(TEXT);

        // < 글꼴 설정 >
        input.setFont(BODY_FONT);

        // < 입력 커서 색상 설정 >
        input.setCaretColor(TEXT);

        // < 테두리 및 내부 여백 설정 >
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(10, 17, 10, 17)
        ));
    }
}