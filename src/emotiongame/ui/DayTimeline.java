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

        setSize(560, 643);
        setLocationRelativeTo(parent);

        // < 팝업 전체 내용을 관리하는 패널 >
        JPanel mainPanel = new JPanel(new BorderLayout(0, 15));

        mainPanel.setBackground(UIStyle.BACKGROUND);

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(19, 21, 19, 21));

        // < 팝업의 기본 콘텐츠 영역 변경 >
        setContentPane(mainPanel);
        // - setContentPane : JDialog의 콘텐츠 영역을 지정한 패널로 변경

        // < 날짜 및 안내 문구 패널 >
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 0, 6));

        headerPanel.setOpaque(false);

        // < 기록 날짜 표시 >
        JLabel dateLabel = new JLabel(
                date.toString(), SwingConstants.CENTER);

        dateLabel.setFont(UIStyle.SUBTITLE_FONT);
        dateLabel.setForeground(UIStyle.TEXT);

        headerPanel.add(dateLabel);

        // < 안내 문구 >
        JLabel description = new JLabel(
                "오늘의 감정 기록", SwingConstants.CENTER);

        description.setFont(UIStyle.SMALL_FONT);
        description.setForeground(UIStyle.SUBTEXT);

        headerPanel.add(description);

        // < 일기 내용에서 감정 추출 >
        DiaryService diaryService = new DiaryService();

        List<String> emotions =
                diaryService.extractEmotions(content);

        // < 캐릭터 이미지 카드 >
        RoundedPanel characterPanel =
                new RoundedPanel(UIStyle.CARD_BACKGROUND);

        characterPanel.setLayout(new BorderLayout());

        characterPanel.setPreferredSize(
                new Dimension(490, 219));

        characterPanel.setBorder(
                BorderFactory.createEmptyBorder(13, 14, 13, 14));

        // < 최종 캐릭터 이미지 표시 >
        JLabel characterLabel = new JLabel();

        characterLabel.setHorizontalAlignment(SwingConstants.CENTER);

        if (emotions.size() == 3) {

            String imagePath =
                    CharacterService.getCharacterPath(emotions);

            URL imageUrl =
                    getClass().getResource(imagePath);

            if (imageUrl != null) {

                ImageIcon imageIcon = new ImageIcon(imageUrl);
                Image image = imageIcon.getImage();

                Image scaledImage = image.getScaledInstance(
                        193, 193, Image.SCALE_REPLICATE
                );

                characterLabel.setIcon(new ImageIcon(scaledImage));
            }
        }

        // < 이미지 라벨을 캐릭터 카드에 추가 >
        characterPanel.add(characterLabel, BorderLayout.CENTER);

        // < 날짜와 캐릭터 영역을 하나의 패널로 관리 >
        JPanel topPanel = new JPanel(new BorderLayout(0, 13));

        topPanel.setOpaque(false);

        topPanel.add(headerPanel, BorderLayout.NORTH);
        topPanel.add(characterPanel, BorderLayout.CENTER);

        // < 팝업 상단에 날짜 및 캐릭터 영역 추가 >
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // < 일기 내용 표시 >
        JTextArea diaryArea = new JTextArea(content);

        diaryArea.setEditable(false);
        diaryArea.setLineWrap(true);

        // < 단어 단위 자동 줄바꿈 >
        diaryArea.setWrapStyleWord(true);

        // < 공통 입력창 디자인 적용 >
        UIStyle.styleTextInput(diaryArea);

        // < 일기 내용 내부 여백 설정 >
        diaryArea.setBorder(
                BorderFactory.createEmptyBorder(15, 17, 15, 17));

        // < 일기 내용의 첫 부분부터 표시 >
        diaryArea.setCaretPosition(0);
        // - setCaretPosition(0) : 텍스트 커서를 첫 번째 위치로 이동

        // < 일기 내용 스크롤 설정 >
        JScrollPane scrollPane = new JScrollPane(diaryArea);

        scrollPane.setBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER));

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // < 스크롤 이동 속도 설정 >
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // < 팝업 중앙에 일기 내용 추가 >
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    // - setDefaultCloseOperation : 창을 닫을 때 옵션
}