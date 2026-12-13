package emotiongame.ui;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;
import java.net.URL;
import emotiongame.service.ApiKeyService;
import java.io.IOException;
import emotiongame.service.DiaryService;
import java.time.*;

// 메인화면 - 패널
public class StartPanel extends JPanel {
    private final DiaryService diaryService = new DiaryService();
    private JButton startButton;

    public StartPanel(MainFrame frame){
        setLayout(null);

        // < 설정 버튼 >
        JButton settingBtn = new JButton("⚙");
        settingBtn.setBounds(10,10,50,40);
        settingBtn.setToolTipText("API 키 설정");
        add(settingBtn);

        // < 설정 페이지 보여주기 >
        settingBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                frame.showSettings();
            }
        });

        // < 앱 종료 버튼 > 
        JButton exitBtn = new JButton("X");
        exitBtn.setBounds(430, 10, 50, 40);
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

        // < 캘린더 버튼 >
        JButton calendarButton = new JButton("캘린더");
        calendarButton.setBounds(150, 420, 200, 50);
        add(calendarButton);

        // < 캘린더 버튼 클릭 이벤트 >
        calendarButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.showCalendar();
            }
        });

        // < 로그아웃 버튼 > (추가)
        JButton logoutBtn = new JButton("로그아웃");
        logoutBtn.setBounds(150, 490, 200, 50);
        add(logoutBtn);

        // < 로그아웃 버튼 클릭 이벤트 > (추가)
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

        // < 게임 제목 >
        JLabel title = new JLabel("AI 감정일기");
        title.setBounds(175,150,150,40);
        // JLabel 내부 가운데 정렬( 기본은 왼쪽 정렬 )
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);

        // < 이미지 파일 가지고 오기 >
        URL imageUrl = getClass().getResource("/images/MainImage/test.png");
        // - getClass() : 현재 객체의 클래스 정보를 가지고 옴

        // < 클래스 패스 확인 코드 >
        System.out.println("클래스 패스 : " + System.getProperty("java.class.path"));

        // < 이미지 파일 확인 >
        if(imageUrl == null) {
            throw new IllegalStateException("이미지 파일을 찾을 수 없어요ㅜㅜ");
        }
        // - 객체나 프로그램이 현재 작업을 정상적으로 실행 할 수 없을 때 ( 이미지를 불러오지 못했을 때)

        // < 파일에서 이미지 읽고, 이미지 수정하고, 이미지를 패널에 추가 >
        ImageIcon imageIcon = new ImageIcon(imageUrl);
        Image image = imageIcon.getImage();
        Image scaledImage = image.getScaledInstance(360, 180, Image.SCALE_REPLICATE);
        JLabel imageLabel = new JLabel(new ImageIcon(scaledImage));
        imageLabel.setBounds(70, 195, 360,180);
        add(imageLabel);
        // - ImageIcon : 자바 스윙에서 이미지를 읽고 화면에 표시하기 위함
        // - Image : 이미지를 수정하기위한 클래스
        // - getScaledInstance : 이미지 크기 조절( 가로 , 세로 , 경계 )
        // - setBounds : JLabel의 위치와 크기 ( 이안에 이미지를 붙임 )

        // < 게임 시작 버튼 >
        startButton = new JButton("게임 시작");
        startButton.setBounds(150, 350, 200, 50);
        add(startButton);

        // < 게임 시작 버튼 클릭 이벤트 >
        startButton.addActionListener(new ActionListener() {
            @Override 
            public void actionPerformed(ActionEvent e) {

                // < 현재 로그인한 사용자 ID >
                String userId = frame.getCurId();

                // < 오늘 일기 작성 여부 확인 >
                if (diaryService.hasDiary(userId, LocalDate.now())) {
                    JOptionPane.showMessageDialog(
                        StartPanel.this,
                        "오늘은 이미 일기를 작성했어요!"
                    );
                    return;
                }

                try{
                    String apiKey = ApiKeyService.loadApiKey();
                    if(apiKey.isEmpty()){
                        JOptionPane.showMessageDialog(StartPanel.this,"설정에서 API KEY를 등록해주세요");
                        return;
                    }
                    frame.showGame();
                } catch(IOException ex){
                    JOptionPane.showMessageDialog(StartPanel.this,"설정에서 API KEY 불러오기 실패");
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
