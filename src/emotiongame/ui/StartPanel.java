package emotiongame.ui;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.net.URL;
import emotiongame.service.SoundService;
import emotiongame.service.ApiKeyService;
import java.io.IOException;
import emotiongame.service.DiaryService;
import java.time.*;

// 메인화면 - 패널
public class StartPanel extends JPanel {
    private final DiaryService diaryService = new DiaryService();
    private JButton startButton;

    public StartPanel(MainFrame frame) {

    setLayout(null);
    setBackground(UIStyle.BACKGROUND);

    // < 설정 버튼 >
    JButton settingBtn = new RoundedButton(
            "⚙", UIStyle.SECONDARY, UIStyle.TEXT);
    settingBtn.setBounds(28, 19, 70, 51);
    settingBtn.setToolTipText("API 키 설정");
    add(settingBtn);

    // < 설정 페이지 보여주기 >
    settingBtn.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            frame.showSettings();
        }
    });

    // < 앱 종료 버튼 >
    JButton exitBtn = new RoundedButton(
            "X", UIStyle.SECONDARY, UIStyle.TEXT);
    exitBtn.setBounds(574, 19, 70, 51);
    add(exitBtn);

    // < 앱 종료 버튼 클릭 이벤트 >
    exitBtn.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            int result = JOptionPane.showConfirmDialog(
                    StartPanel.this,
                    "프로그램을 종료하시겠습니까?",
                    "앱 종료",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                System.exit(0);
            }
        }
    });

    // < 게임 제목 >
    JLabel title = new JLabel("AI 감정일기");
    title.setBounds(56, 84, 560, 51);
    title.setHorizontalAlignment(SwingConstants.CENTER);
    title.setFont(UIStyle.TITLE_FONT);
    title.setForeground(UIStyle.TEXT);
    add(title);

    // < 게임 안내 문구 >
    JLabel description = new JLabel("오늘도 함께 성장해요.");
    description.setBounds(56, 141, 560, 32);
    description.setHorizontalAlignment(SwingConstants.CENTER);
    description.setFont(UIStyle.SMALL_FONT);
    description.setForeground(UIStyle.SUBTEXT);
    add(description);

    // < 캐릭터 이미지 패널 >
    RoundedPanel characterPanel = new RoundedPanel(UIStyle.CARD_BACKGROUND);
    // - 캐릭터를 담을 판(흰판)

    characterPanel.setLayout(null);
    characterPanel.setBounds(56, 186, 560, 257);
    add(characterPanel);

    // < 이미지 파일 가지고 오기 >
    URL imageUrl = getClass().getResource("/images/MainImage/test.png");

    // < 클래스 패스 확인 코드 >
    System.out.println("클래스 패스 : " + System.getProperty("java.class.path"));

    // < 이미지 파일 확인 >
    if (imageUrl == null) {
        System.out.println("이미지 파일을 찾을 수 없어요ㅜㅜ");
    }
    // 

    // < 이미지 불러오기 및 크기 조절 >
    ImageIcon imageIcon = new ImageIcon(imageUrl);
    Image image = imageIcon.getImage();

    Image scaledImage = image.getScaledInstance(462, 231, Image.SCALE_REPLICATE);
    // Image.SCALE_REPLICATE : 안티엘리어싱

    JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
    imageLabel.setBounds(49, 13, 462, 231);
    // - image 는 원시 이미지, imageIcon 은 이미지를 부품에 넣을 수 있도록 감싼것

    characterPanel.add(imageLabel);

    // < 게임 시작 버튼 >
    startButton = new RoundedButton("일기 작성하기", UIStyle.PRIMARY, UIStyle.PRIMARY_TEXT);

    startButton.setBounds(91, 469, 490, 62);
    add(startButton);

    // < 게임 시작 버튼 클릭 이벤트 >
    startButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            // < 현재 로그인한 사용자 ID >
            String userId = frame.getCurId();

            // < 오늘 일기 작성 여부 확인 >
            if (diaryService.hasDiary(userId, LocalDate.now())) {
                JOptionPane.showMessageDialog( StartPanel.this, "오늘은 이미 일기를 작성했어요!");
                return;
            }

            try {
                String apiKey = ApiKeyService.loadApiKey(userId);

                if (apiKey.isEmpty()) {
                    SoundService.play("/sounds/ui/error.wav");
                    JOptionPane.showMessageDialog(
                            StartPanel.this,
                            "설정에서 API KEY를 등록해주세요"
                    );

                    return;
                }

                frame.showGame();

            } catch (IOException ex) {
                SoundService.play("/sounds/ui/error.wav");
                JOptionPane.showMessageDialog(
                        StartPanel.this,
                        "설정에서 API KEY 불러오기 실패"
                );
            }
        }
    });

    // < 캘린더 버튼 >
    JButton calendarButton = new RoundedButton(
            "캘린더", UIStyle.SECONDARY, UIStyle.TEXT);

    calendarButton.setBounds(91, 546, 490, 62);
    add(calendarButton);

    // < 캘린더 버튼 클릭 이벤트 >
    calendarButton.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            frame.showCalendar();
        }
    });

    // < 컬렉션 버튼 >
    JButton collectionBtn = new RoundedButton(
            "컬렉션", UIStyle.SECONDARY, UIStyle.TEXT);

    collectionBtn.setBounds(91, 624, 490, 62);
    add(collectionBtn);

    // < 컬렉션 버튼 클릭 이벤트 >
    collectionBtn.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {
            frame.showCollection();
        }
    });

    // < 로그아웃 버튼 >
    JButton logoutBtn = new RoundedButton(
            "로그아웃", UIStyle.SECONDARY, UIStyle.TEXT);

    logoutBtn.setBounds(91, 701, 490, 62);
    add(logoutBtn);

    // < 로그아웃 버튼 클릭 이벤트 >
    logoutBtn.addActionListener(new ActionListener() {
        public void actionPerformed(ActionEvent e) {

            int result = JOptionPane.showConfirmDialog(
                    StartPanel.this,
                    "로그아웃 하시겠습니까?",
                    "로그아웃",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                frame.logout();
            }
        }
    });
}

    // < 오늘 일기 여부에 따라 버튼이 비활성화 됌 >
    public void reStart(String userId) {
        boolean written = diaryService.hasDiary(userId, LocalDate.now());
        if (written) {
            startButton.setText("오늘 일기 작성 완료!");
            startButton.setEnabled(false);
        } else {
            startButton.setText("일기 작성하기");
            startButton.setEnabled(true);
        }
    }
}
