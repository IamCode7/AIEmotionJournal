package emotiongame.ui;

import javax.swing.*;
import java.awt.*;


/*
< 사용자 관리 경로 >
1. 사용자 개인 정보 관리 : C:\Users\Admin\.ai-emotion-journal\ users-plain.properties
2. 계정 별 사용자 일기 관리 : C:\Users\Admin\ai-emotion-journal\ user-data
*/

// < 메인화면 >
public class MainFrame extends JFrame {
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);
    // == mainPanel.setLayout(cardLayout);
    private String curId;
    private CalendarPanel calendarPanel;
    private StartPanel startPanel;
    private CollectionPanel collectionPanel;
    private SettingsPanel settingsPanel;

    public MainFrame(){
        // < 공통 팝업 디자인 설정 >
        UIManager.put("OptionPane.background", UIStyle.BACKGROUND);
        UIManager.put("Panel.background", UIStyle.BACKGROUND);
        UIManager.put("OptionPane.messageForeground", UIStyle.TEXT);
        UIManager.put("OptionPane.messageFont", UIStyle.BODY_FONT);
        UIManager.put("OptionPane.buttonFont", UIStyle.BUTTON_FONT);

        setTitle("AI 감정일기");
        setSize(700, 900);
        setResizable(false);
        // 메인 패널에 로그인 화면, 홈 화면, 게임 화면 추가
        mainPanel.add(new LoginPanel(this), "LOGIN");
        startPanel = new StartPanel(this);
        mainPanel.add(startPanel, "START");
        mainPanel.add(new GamePanel(this),"GAME");
        settingsPanel = new SettingsPanel(this);
        mainPanel.add(settingsPanel, "SETTINGS");
        calendarPanel = new CalendarPanel(this);
        mainPanel.add(calendarPanel, "CALENDAR");
        collectionPanel = new CollectionPanel(this);
        mainPanel.add(collectionPanel, "COLLECTION");
        add(mainPanel);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    // < 게임화면 보여주기 >
    public void showGame() {
        cardLayout.show(mainPanel, "GAME");
    }

    // < 설정화면 보여주기 >
    public void showSettings() {
        // < 현재 계정의 API Key 등록 상태 갱신 >
        settingsPanel.apiKeyStatus();
        cardLayout.show(mainPanel, "SETTINGS");
        cardLayout.show(mainPanel, "SETTINGS");
    }

    // < 캘린더 화면 보여주기 >
    public void showCalendar() {
        calendarPanel.refreshCalendar();
        cardLayout.show(mainPanel, "CALENDAR");
    }

    // < 컬렉션 화면 보여주기 >
    public void showCollection() {
        collectionPanel.refreshCollection();
        cardLayout.show(mainPanel, "COLLECTION");
    }

    // < 홈 화면 보여주기 >
    public void showStart() {
        startPanel.reStart(curId);
        cardLayout.show(mainPanel, "START");
    }

    // < 로그인 성공시 아이디 저장 & 홈 화면 이동 >
    public void loginSuccess(String id){
        this.curId = id;
        showStart();
    }

    // < 로그아웃 > 
    public void logout() {
        curId = null;
        cardLayout.show(mainPanel, "LOGIN");
    }

    // < 현재 아이디 가지고 오기 >
    public String getCurId() {
        return curId;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame();
        });
    }
}
