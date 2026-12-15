/*
--- MainFrame ---
프로그램 창을 띄우고, 6장의 창을 관리, 로그인 한 사람의 아이디 기억
-----------------
>> MainFrame() : 공통 팝업 디자인 설정, 메인 패널에 로그인, 게임 시작, 게임, 캘린더, 컬렉션 화면 붙이기.
>> showGame() : 게임화면 보여주기
>> showSettings() : 설정화면 보여주기, api 연결되었는지 확인
>> showCalender() : 캘린더 화면 보여주기, 달력 갱신
>> showCallection() : 컬렉션 화면 보여주기, 캐릭터 파일에서 읽기
>> showStart() : 홈 화면 보여주기, 오늘 일기를 썻는지 확인
>> loginSuccess() : 로그인 성공시 아이디 저장, 홈 화면 이동
>> logout() : 아이디 초기화, 메인화면으로 이동하기
>> getCurId() : 현재 아이디 가지고 오기

>>> MAIN : 화면 실행

*/

package emotiongame.ui;

import emotiongame.service.SoundService;
import javax.swing.*;
import java.awt.*;


/*
< 저장 파일 경로 >
- 기준 위치 : 프로그램을 실행한 폴더 (보통 AIEmotionJournal 프로젝트 폴더)
- 계정 폴더 : 아이디를 16진수로 바꾼 이름 (예: 아이디 abc -> 616263)

1. 계정 정보 (아이디=비밀번호) : data/users-plain.properties
2. 계정별 일기 (하루에 파일 1개, 파일 이름은 날짜) : data/user-data/616263/diaries/2026-12-15.txt
3. 계정별 컬렉션 (캐릭터 이미지=처음 얻은 시각) : data/user-data/616263/collection.properties
4. 계정별 API 키 : data/user-data/616263/config.properties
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
        SoundService.playBgm("/sounds/bgm/diary.wav");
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
            new MainFrame();
    }
}
