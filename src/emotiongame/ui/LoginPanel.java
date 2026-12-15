/*
--- LoginFrame ---
적힌 아이디 비번을 UserService로 보내고 확인 -> 성공여부에 따라 다음 동작
-----------------
>> LoginPanel() :  [new LoginPanel(this)로 호출] 여러가지 패널을 붙임
>> submit() : 회원가입이면 true 반환

>>> MAIN : 화면 실행

*/

package emotiongame.ui;

import emotiongame.service.SoundService;
import emotiongame.service.UserService;
import java.io.IOException;
import java.util.*;
import javax.swing.*;
import emotiongame.service.UserService;

public class LoginPanel extends JPanel {
    // <login이나 register 호출>
    private final UserService userService = new UserService();
    // <아이디 입력>
    private final JTextField idField = new JTextField();
    // <비밀번호 입력>
    private final JPasswordField passwordField = new JPasswordField();


    public LoginPanel(MainFrame frame) {

        setLayout(null);
        setBackground(UIStyle.BACKGROUND);

        // < 로그인 화면 제목 >
        JLabel title = new JLabel("AI 감정일기", SwingConstants.CENTER);
        title.setBounds(56, 116, 560, 51);
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.TEXT);
        add(title);

        // < 로그인 화면 안내 문구 >
        JLabel description = new JLabel(
                "오늘도 함께 성장해요.", SwingConstants.CENTER);
        description.setBounds(56, 180, 560, 32);
        description.setFont(UIStyle.SMALL_FONT);
        description.setForeground(UIStyle.SUBTEXT);
        add(description);

        // < 로그인 카드 패널 >
        RoundedPanel loginCard = new RoundedPanel(UIStyle.CARD_BACKGROUND);
        loginCard.setLayout(null);
        loginCard.setBounds(91, 244, 490, 386);
        add(loginCard);

        // < 아이디 라벨 >
        JLabel idLabel = new JLabel("아이디");
        idLabel.setBounds(49, 32, 392, 32);
        idLabel.setFont(UIStyle.BODY_FONT);
        idLabel.setForeground(UIStyle.TEXT);
        loginCard.add(idLabel);

        // < 아이디 입력창 >
        idField.setBounds(49, 71, 392, 57);
        UIStyle.styleTextInput(idField);
        loginCard.add(idField);

        // < 비밀번호 라벨 >
        JLabel passwordLabel = new JLabel("비밀번호");
        passwordLabel.setBounds(49, 148, 392, 32);
        passwordLabel.setFont(UIStyle.BODY_FONT);
        passwordLabel.setForeground(UIStyle.TEXT);
        loginCard.add(passwordLabel);

        // < 비밀번호 입력창 >
        passwordField.setBounds(49, 186, 392, 57);
        UIStyle.styleTextInput(passwordField);
        loginCard.add(passwordField);

        // < 로그인 버튼 >
        JButton loginBtn = new RoundedButton(
                "로그인", UIStyle.PRIMARY, UIStyle.PRIMARY_TEXT);
        loginBtn.setBounds(49, 283, 182, 57);
        loginCard.add(loginBtn);

        // < 회원가입 버튼 >
        JButton registerButton = new RoundedButton(
                "회원가입", UIStyle.SECONDARY, UIStyle.TEXT);
        registerButton.setBounds(259, 283, 182, 57);
        loginCard.add(registerButton);

        // < 로그인 및 회원가입 이벤트 >
        loginBtn.addActionListener(e -> submit(frame, false));
        registerButton.addActionListener(e -> submit(frame, true));
    }

    // < 회원가입, 로그인 이벤트 처리 >
    private void submit(MainFrame frame, boolean registering) {
        String id = idField.getText().trim();
        char[] password = passwordField.getPassword();
        // - getPassword() : 입력된 비밀번호를 char로 가지고 옴

        try {
            if (registering) {
                // < 아이디 중복이 아니면 true 저장 >
                boolean registered = userService.register(id, password);
                // < 중복 -> 이미 사용 중인 아이디, 중복X -> 가입 완료! >
                if (registered) {
                    SoundService.play("/sounds/ui/success.wav");
                    JOptionPane.showMessageDialog(this, "가입 완료! 다시 로그인해 주세요.");
                } else {
                    SoundService.play("/sounds/ui/error.wav");
                    JOptionPane.showMessageDialog(this, "이미 사용 중인 아이디입니다.");
                }
                return;
            }

            // < 저장된 비번이 있으면 true > 
            boolean loggedIn = userService.login(id, password);

            // < 저장된 비번이 있다면 메인화면 보여주기 >
            if (loggedIn) {
                SoundService.play("/sounds/ui/success.wav");
                frame.loginSuccess(id);
            } else {
                SoundService.play("/sounds/ui/error.wav");
                JOptionPane.showMessageDialog(this, "아이디 또는 비밀번호가 올바르지 않습니다.");
            }
            // < 아이디가 조건에 맞지 않을 때 >
        } catch (IllegalArgumentException e) {
            SoundService.play("/sounds/ui/error.wav");
            JOptionPane.showMessageDialog(this, e.getMessage());
            // - service 클래스의 예외 처리 실행 파일

            // < 파일처리에 오류가 생겼을 때 >
        } catch (IOException e) {
            SoundService.play("/sounds/ui/error.wav");
            JOptionPane.showMessageDialog(this, "계정 파일을 읽거나 저장하지 못했습니다.");
            

        } finally {
            // < 비밀 번호가 틀리거나 맞았을때 칸에서 지우는 역할 >
            passwordField.setText("");
        }
    }
}
