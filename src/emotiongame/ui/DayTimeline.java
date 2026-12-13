package emotiongame.ui;

import emotiongame.service.DiaryService;
import emotiongame.service.CharacterService;
import java.awt.*;
import java.net.URL;
import javax.swing.*;
import java.util.List;
import java.time.LocalDate;

// < 최종 결과 발표 전 타임라인 모달 팝업 >
public class DayTimeline extends JDialog {

    
    // < 파일에 있는 일기기록을 가지고와 날짜를 누르면 띄움 >
    public DayTimeline(JFrame parent, LocalDate date, String content) {
        
        super(parent, date.toString() + " 감정 기록", true);
        setSize(400, 500);
        setLocationRelativeTo(parent);
        
        // < 일기 내용에서 감정 추출 >
        DiaryService diaryService = new DiaryService();
        List<String> emotions = diaryService.extractEmotions(content);

        // < 최종 캐릭터 이미지 표시 >
        JLabel characterLabel = new JLabel();
        characterLabel.setHorizontalAlignment(SwingConstants.CENTER);

        if (emotions.size() == 3) {
            String imagePath = CharacterService.getCharacterPath(emotions);
            URL imageUrl = getClass().getResource(imagePath);

            if (imageUrl != null) {
                ImageIcon imageIcon = new ImageIcon(imageUrl);
                Image image = imageIcon.getImage();
                Image scaledImage = image.getScaledInstance(
                    150, 150, Image.SCALE_REPLICATE
                );

                characterLabel.setIcon(new ImageIcon(scaledImage));
            }
        }

        add(characterLabel, BorderLayout.NORTH);

        JTextArea diaryArea = new JTextArea(content);
        diaryArea.setEditable(false);
        diaryArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(diaryArea);
        add(scrollPane, BorderLayout.CENTER);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }
    // - setDefaultCloseOperation : 창을 닫을 때 옵션
}
