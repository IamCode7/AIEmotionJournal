package emotiongame.ui;

import javax.swing.*;
import java.awt.*;
import emotiongame.service.SoundService;
import java.awt.event.ActionEvent;


public class RoundedButton extends JButton {

    // < 둥근 버튼 생성자 >
    public RoundedButton(String text, Color background, Color foreground) {
        super(text);
        setBackground(background);
        setForeground(foreground);
        setFont(UIStyle.BUTTON_FONT);
        // < 기존 버튼 배경 제거 >
        setContentAreaFilled(false);
        setOpaque(false);

        // < 기존 버튼 테두리 제거 >
        setBorderPainted(false);
        // - 기존 디자인이 새로운 디자인과 중복되는 것 방지

        // < 버튼 내부 여백 설정 >
        setBorder(BorderFactory.createEmptyBorder(10, 17, 10, 17));
        // < 마우스 커서 변경 >
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        // < 마우스가 버튼 위에 있는 상태 감지 >
        setRolloverEnabled(true);
    }

    protected void fireActionPerformed(ActionEvent e) {
        SoundService.play("/sounds/ui/click.wav");
        super.fireActionPerformed(e);
    }

    // < 둥근 버튼 배경 그리기 >
    protected void paintComponent(Graphics g) {

        Graphics2D g2 = (Graphics2D) g.create();

        // < 부드러운 테두리 설정 > - 안티앨리어싱
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // < 버튼의 현재 상태 가져오기 >
        ButtonModel model = getModel();

        // < 기본 배경색 가져오기 >
        Color background = getBackground();

        // < 버튼 상태별 배경색 변경 >
        if (!isEnabled()) {
            background = UIStyle.BORDER;
        } else if (model.isPressed() && model.isArmed()) {
            background = adjustBrightness(background, -8);
        } else if (model.isRollover()) {
            background = adjustBrightness(background, 12);
        }
        // - 조건 : 버튼 비활성, 버튼 누르고 있을 때, 버튼이 호버 상태일 때

        // < 버튼 배경색 설정 >
        g2.setColor(background);

        // < 둥근 사각형 그리기 >
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        g2.dispose();

        // < 기존 버튼의 텍스트 및 아이콘 그리기 >
        super.paintComponent(g);
    }

    // < 색상 밝기 조절 >
    private Color adjustBrightness(Color color, int amount) {

        int red = Math.max(0, Math.min(255, color.getRed() + amount));
        int green = Math.max(0, Math.min(255, color.getGreen() + amount));
        int blue = Math.max(0, Math.min(255, color.getBlue() + amount));
        return new Color(red, green, blue);
    }
}