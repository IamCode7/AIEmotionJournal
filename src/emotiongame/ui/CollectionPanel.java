package emotiongame.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import emotiongame.service.CollectionService;
import emotiongame.service.CharacterService;
import emotiongame.service.SoundService;
import java.util.List;
import java.util.ArrayList;
import java.util.Properties;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;


public class CollectionPanel extends JPanel {

    private final MainFrame frame;
    private final CollectionService collectionService = new CollectionService();
    private final List<JLabel> cards = new ArrayList<>();

    // < 전체 수집 현황 라벨 >
    private JLabel countLabel;

    // < 캐릭터 획득 완료 배경색 >
    private static final Color ACQUIRED_COLOR =
            new Color(229, 237, 223);

    public CollectionPanel(MainFrame frame) {

        this.frame = frame;
        setLayout(null);

        // < 전체 화면 배경색 설정 >
        setBackground(UIStyle.BACKGROUND);

        // < 컬렉션 화면 제목 >
        JLabel title = new JLabel("나의 컬렉션");
        title.setBounds(140, 19, 392, 51);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.TEXT);
        add(title);

        // < 전체 수집 현황 카드 >
        RoundedPanel countPanel =
                new RoundedPanel(UIStyle.CARD_BACKGROUND);

        countPanel.setLayout(new BorderLayout());
        countPanel.setBounds(28, 84, 616, 58);
        countPanel.setBorder(
                BorderFactory.createEmptyBorder(6, 7, 6, 7));
        add(countPanel);

        // < 전체 수집 현황 >
        countLabel = new JLabel("전체 수집 현황: 0 / 55개");
        countLabel.setHorizontalAlignment(SwingConstants.CENTER);
        countLabel.setFont(UIStyle.BODY_FONT);
        countLabel.setForeground(UIStyle.TEXT);

        countPanel.add(countLabel, BorderLayout.CENTER);

        // < 홈으로 이동 버튼 >
        JButton homeBtn = new RoundedButton(
                "홈", UIStyle.SECONDARY, UIStyle.TEXT);

        homeBtn.setBounds(28, 19, 98, 51);
        add(homeBtn);

        homeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.showStart();
            }
        });

        // < 성장 단계별 컬렉션 탭 >
        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.setBounds(28, 161, 616, 643);
        tabbedPane.setFont(UIStyle.BUTTON_FONT);
        tabbedPane.setBackground(UIStyle.SECONDARY);
        tabbedPane.setForeground(UIStyle.TEXT);

        tabbedPane.addTab("유아기", createStagePanel(1));
        tabbedPane.addTab("성장기", createStagePanel(2));
        tabbedPane.addTab("성체", createStagePanel(3));

        add(tabbedPane);
    }

    // < 성장 단계별 캐릭터 카드 생성 >
    private JScrollPane createStagePanel(int stage) {

        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new GridLayout(0, 3, 14, 13));

        // < 카드 패널 배경색 설정 >
        cardPanel.setBackground(UIStyle.BACKGROUND);

        // < 카드 패널 내부 여백 설정 >
        cardPanel.setBorder(
                BorderFactory.createEmptyBorder(13, 14, 13, 14));

        // < 성장 단계별 이미지 경로 가져오기 >
        List<String> paths = CharacterService.getStagePaths(stage);

        for (String imagePath : paths) {

            // < 둥근 캐릭터 카드 생성 >
            RoundedPanel roundedCard =
                    new RoundedPanel(UIStyle.CARD_BACKGROUND);

            roundedCard.setLayout(new BorderLayout());

            roundedCard.setBorder(
                    BorderFactory.createEmptyBorder(6, 7, 6, 7));

            roundedCard.setPreferredSize(
                    new Dimension(168, 180));

            // < 카드 내부 라벨 생성 >
            JLabel card = new JLabel("?");

            // < 미획득 캐릭터 글꼴 및 색상 설정 >
            card.setFont(UIStyle.TITLE_FONT);
            card.setForeground(UIStyle.SUBTEXT);

            // < 카드 내부 가운데 정렬 >
            card.setHorizontalAlignment(SwingConstants.CENTER);

            // < 이미지 아래에 텍스트 배치 >
            card.setHorizontalTextPosition(SwingConstants.CENTER);
            card.setVerticalTextPosition(SwingConstants.BOTTOM);
            card.setIconTextGap(10);
            // - setIconTextGap : 이미지와 날짜 사이의 간격

            // < 카드 테두리 설정 >
            // - 기존 JLabel 테두리 대신 RoundedPanel의 둥근 테두리 사용

            // < 라벨 객체에 이미지 경로 저장 >
            card.putClientProperty("imagePath", imagePath);

            // < 라벨 객체에 부모 카드 저장 >
            card.putClientProperty("roundedCard", roundedCard);
            // - 화면 갱신 시 부모 카드의 배경색을 변경하기 위함

            // < 둥근 카드 안에 라벨 추가 >
            roundedCard.add(card, BorderLayout.CENTER);

            // < 카드 화면에 추가 >
            cardPanel.add(roundedCard);

            // < 전체 카드 관리 리스트에 추가 >
            cards.add(card);
        }

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UIStyle.BACKGROUND);

        wrapper.add(cardPanel, BorderLayout.NORTH);
        // - 카드가 적어도 화면 위쪽부터 배치되도록 설정

        JScrollPane scrollPane = new JScrollPane(wrapper);

        // < 스크롤 디자인 설정 >
        scrollPane.setBorder(
                BorderFactory.createEmptyBorder());

        scrollPane.getViewport().setBackground(
                UIStyle.BACKGROUND);

        // < 스크롤 방향 설정 >
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);

        // < 마우스 휠 스크롤 속도 설정 >
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        return scrollPane;
    }

    // < 컬렉션 화면 갱신 >
    public void refreshCollection() {

        Properties collection = new Properties();

        try {
            collection = collectionService.loadCollection(frame.getCurId());
        } catch (IOException e) {
            SoundService.play("/sounds/ui/error.wav");
            JOptionPane.showMessageDialog(
                    frame,
                    "컬렉션을 불러오지 못했습니다."
            );
        }

        // < 획득한 캐릭터 개수 >
        int acquiredCount = 0;

        for (JLabel card : cards) {

            String imagePath =
                    (String) card.getClientProperty("imagePath");

            // < 라벨에 저장된 부모 카드 가져오기 >
            RoundedPanel roundedCard =
                    (RoundedPanel) card.getClientProperty("roundedCard");

            // < 기존 카드 초기화 >
            card.setText("?");
            card.setIcon(null);

            // < 미획득 카드 디자인으로 초기화 >
            card.setFont(UIStyle.TITLE_FONT);
            card.setForeground(UIStyle.SUBTEXT);

            roundedCard.setBackground(UIStyle.CARD_BACKGROUND);

            // < 획득한 캐릭터 확인 >
            if (collection.containsKey(imagePath)) {

                acquiredCount++;

                // < 획득한 카드 배경색 변경 >
                roundedCard.setBackground(ACQUIRED_COLOR);

                URL imageUrl = getClass().getResource(imagePath);

                if (imageUrl != null) {

                    // < 이미지 불러오기 및 크기 조절 >
                    ImageIcon imageIcon = new ImageIcon(imageUrl);
                    Image image = imageIcon.getImage();

                    Image scaledImage = image.getScaledInstance(
                            116, 116, Image.SCALE_REPLICATE
                    );

                    // < 최초 획득 날짜 가져오기 >
                    String acquiredTime = collection.getProperty(imagePath);

                    String acquiredDate = LocalDateTime.parse(acquiredTime)
                            .toLocalDate().toString();

                    // < 카드에 이미지와 날짜 표시 >
                    card.setIcon(new ImageIcon(scaledImage));
                    card.setText(acquiredDate);

                    // < 획득 날짜 글꼴 및 색상 설정 >
                    card.setFont(UIStyle.SMALL_FONT);
                    card.setForeground(UIStyle.TEXT);
                }
            }

            // < 변경된 카드 디자인 다시 그리기 >
            roundedCard.repaint();
        }

        // < 전체 수집 현황 표시 >
        countLabel.setText("전체 수집 현황: "
                + acquiredCount + " / " + cards.size() + "개");
    }
}