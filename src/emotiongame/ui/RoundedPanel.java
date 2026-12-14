package emotiongame.ui;

import javax.swing.*;
import java.awt.*;

public class RoundedPanel extends JPanel {

    // < 둥근 패널 생성자 >
    public RoundedPanel(Color background) {

        setBackground(background);

        // < 기본 사각형 배경 제거 >
        setOpaque(false);

        // < 패널 내부 여백 설정 >
        setBorder(BorderFactory.createEmptyBorder(15, 17, 15, 17));
    }

    // < 둥근 패널 그리기 >
    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        // < 안티앨리어싱 설정 >
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        // < 둥근 패널 배경 그리기 >
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

        // < 둥근 패널 테두리 그리기 >
        g2.setColor(UIStyle.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g2.dispose();
    }
}