package emotiongame.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import emotiongame.service.ApiKeyService;
import emotiongame.service.SoundService;

import java.io.IOException;
import emotiongame.service.ApiKeyService;

public class SettingsPanel extends JPanel {

    private JLabel apiStatusLbl = new JLabel();

    // < 현재 로그인한 사용자 정보를 가져오기 위한 MainFrame >
    private final MainFrame frame;

    // < API 등록 완료 상태 색상 >
    private static final Color REGISTERED_COLOR =
            new Color(82, 115, 74);

    // < API 미등록 및 오류 상태 색상 >
    private static final Color ERROR_COLOR =
            new Color(173, 98, 89);

    // < 삭제 버튼 배경색 >
    private static final Color DELETE_BACKGROUND =
            new Color(242, 222, 218);

    public SettingsPanel(MainFrame frame) {

        // < MainFrame 객체 저장 >
        this.frame = frame;

        // < 설정 제목 >
        setLayout(null);

        // < 전체 화면 배경색 설정 >
        setBackground(UIStyle.BACKGROUND);

        JLabel title = new JLabel("설정");
        title.setBounds(140, 19, 392, 51);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.TEXT);
        add(title);

        // < 뒤로가기 버튼 >
        JButton backBtn = new RoundedButton(
                "←", UIStyle.SECONDARY, UIStyle.TEXT);

        backBtn.setBounds(28, 19, 70, 51);
        add(backBtn);

        // < 뒤로가기 버튼 클릭 이벤트 >
        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.showStart();
            }
        });

        // < API Key 관리 카드 >
        RoundedPanel apiPanel =
                new RoundedPanel(UIStyle.CARD_BACKGROUND);

        apiPanel.setLayout(null);
        apiPanel.setBounds(42, 116, 588, 360);
        add(apiPanel);

        // < API Key 관리 제목 >
        JLabel apiTitle = new JLabel("API Key 관리");

        apiTitle.setBounds(28, 19, 532, 45);
        apiTitle.setFont(UIStyle.SUBTITLE_FONT);
        apiTitle.setForeground(UIStyle.TEXT);

        apiPanel.add(apiTitle);

        // < API Key 안내 문구 >
        JLabel apiDescription = new JLabel("AI 감정 분석에 필요한 API Key를 관리합니다.");

        apiDescription.setBounds(28, 64, 532, 39);
        apiDescription.setFont(UIStyle.SMALL_FONT);
        apiDescription.setForeground(UIStyle.SUBTEXT);

        apiPanel.add(apiDescription);

        // < api키 설정 칸 >
        JButton apiKeyBtn = new RoundedButton(
                "API KEY 설정",
                UIStyle.PRIMARY,
                UIStyle.PRIMARY_TEXT
        );

        apiKeyBtn.setBounds(28, 186, 532, 62);
        apiPanel.add(apiKeyBtn);

        // < api 설정 클릭 버튼 메서드 >
        apiKeyBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showApiKeyDialog();
            }
        });

        // < api 키 삭제 버튼 >
        JButton deleteApiKeyBtn = new RoundedButton(
                "API KEY 삭제",
                DELETE_BACKGROUND,
                ERROR_COLOR
        );

        deleteApiKeyBtn.setBounds(28, 264, 532, 62);
        apiPanel.add(deleteApiKeyBtn);

        // < api 키 삭제 버튼 이벤트 >
        deleteApiKeyBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                showDeleteApiKeyDialog();
            }
        });

        // < api 등록 활성화 표시 >
        apiStatusLbl.setBounds(28, 116, 532, 39);
        apiStatusLbl.setFont(UIStyle.BUTTON_FONT);
        apiPanel.add(apiStatusLbl);

        // < 등록 상태와 버튼 사이 구분선 >
        JSeparator separator = new JSeparator();

        separator.setBounds(28, 161, 532, 3);
        separator.setForeground(UIStyle.BORDER);

        apiPanel.add(separator);

        apiKeyStatus();
    }

    // < api 등록 상태 확인 메서드 >
    public void apiKeyStatus() {

        // < 현재 로그인한 사용자 ID 가져오기 >
        String userId = frame.getCurId();

        // < 로그인 전에는 API Key 조회하지 않음 >
        if (userId == null) {
            apiStatusLbl.setText("로그인 후 확인 가능");
            apiStatusLbl.setForeground(UIStyle.SUBTEXT);
            return;
        }

        try {

            // < 현재 사용자의 API Key 불러오기 >
            String apiKey = ApiKeyService.loadApiKey(userId);

            if (apiKey.isEmpty()) {

                apiStatusLbl.setText("● API Key 미등록");
                apiStatusLbl.setForeground(ERROR_COLOR);

            } else {

                apiStatusLbl.setText("● API Key 등록됨");
                apiStatusLbl.setForeground(REGISTERED_COLOR);
            }

        } catch (IOException e) {

            apiStatusLbl.setText("● API Key 확인 실패");
            apiStatusLbl.setForeground(ERROR_COLOR);
        }
    }

    // < API KEY 입력창 >
    private void showApiKeyDialog() {

        JPasswordField keyField = new JPasswordField(30);

        // < 공통 입력창 디자인 적용 >
        UIStyle.styleTextInput(keyField);

        // < 기존에 저장된 API 키 불러오기 >
        try {

            String savedApiKey =
                    ApiKeyService.loadApiKey(frame.getCurId());

            keyField.setText(savedApiKey);

        } catch (IOException e) {

            SoundService.play("/sounds/ui/error.wav");
            JOptionPane.showMessageDialog(this, "API Key 불러오기 실패");

            return;
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                keyField,
                "API_KEY 설정",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {

            String apiKey =
                    new String(keyField.getPassword()).trim();

            if (apiKey.isEmpty()) {

                SoundService.play("/sounds/ui/error.wav");
                JOptionPane.showMessageDialog(this, "API Key를 입력해주세요.");

                return;
            }

            try {
                // < 현재 로그인한 계정에 API Key 저장 >
                ApiKeyService.saveApiKey(frame.getCurId(), apiKey);
                apiKeyStatus();
                SoundService.play("/sounds/ui/success.wav");
                JOptionPane.showMessageDialog(this, "API Key 저장 완료");
            } catch (IOException e) {
                SoundService.play("/sounds/ui/error.wav");
                JOptionPane.showMessageDialog(this, "API Key 저장 실패");
            }
        }
    }

    // - this : 현재 창 기준으로 출력
    // - 3번쨰 : 창 제목
    // - 마지막 : 이미지 출력 X
    // - keyField.getpassword() : char 형식으로 가지고 옴

    // < api 키 삭제 확인창 >
    private void showDeleteApiKeyDialog() {

        int result = JOptionPane.showConfirmDialog(
                this,
                "지정된 API KEY를 삭제하시겠습니까?",
                "API KEY 삭제",
                JOptionPane.YES_NO_OPTION
        );

        if (result == JOptionPane.YES_OPTION) {

            try {

                // < 현재 로그인한 계정의 API Key 삭제 >
                ApiKeyService.deleteApiKey(frame.getCurId());

                apiKeyStatus();

                SoundService.play("/sounds/ui/success.wav");
                JOptionPane.showMessageDialog(
                        this, "API key 삭제 완료");

            } catch (IOException e) {

                SoundService.play("/sounds/ui/error.wav");
                JOptionPane.showMessageDialog(
                        this, "API key 삭제 실패");
            }
        }
    }
}