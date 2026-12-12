package emotiongame.ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import emotiongame.service.ApiKeyService;
import java.io.IOException;

public class SettingsPanel extends JPanel {
    private JLabel apiStatusLbl = new JLabel();
    public SettingsPanel(MainFrame frame) {

        // < 설정 제목 >
        setLayout(null);
        JLabel title = new JLabel("설정");
        title.setBounds(70,10,200,40);
        add(title);

        // < 뒤로가기 버튼 >
        JButton backBtn = new JButton("←");
        backBtn.setBounds(10,10,50,40);
        add(backBtn);

        // < 뒤로가기 버튼 클릭 이벤트 >
        backBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                frame.showStart();
            }
        });

        // < api키 설정 칸 >
        JButton apiKeyBtn = new JButton("API KEY 설정");
        apiKeyBtn.setBounds(20,80,455,50);
        add(apiKeyBtn);

        // < api 설정 클릭 버튼 메서드 >
        apiKeyBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                showApiKeyDialog();
            }
        });

        // < api 키 삭제 버튼 >
        JButton deleteApiKeyBtn = new JButton("API KEY 삭제");
        deleteApiKeyBtn.setBounds(20, 140, 455, 50);
        add(deleteApiKeyBtn);

        // < api 키 삭제 버튼 이벤트 >
        deleteApiKeyBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e){
                showDeleteApiKeyDialog();
            }
        });

        // < api 등록 활성화 표시 >
        apiStatusLbl.setBounds(20,200,455,30);
        add(apiStatusLbl);
        apiKeyStatus();
    }

    // < api 등록 상태 확인 메서드 >
    private void apiKeyStatus() {
        try {
            String apiKey = ApiKeyService.loadApiKey();

            if (apiKey.isEmpty()) {
                apiStatusLbl.setText("API Key 미등록");
                apiStatusLbl.setForeground(Color.RED);
            } else {
                apiStatusLbl.setText("API Key 등록됨");
                apiStatusLbl.setForeground(new Color(0, 128, 0));
            }
        } catch (IOException e) {
            apiStatusLbl.setText("API Key 확인 실패");
            apiStatusLbl.setForeground(Color.RED);
    }
        
    }

    // < API KEY 입력창 >
    private void showApiKeyDialog(){
        JPasswordField keyField = new JPasswordField(30);
        
        // < 기존에 저장된 API 키 불러오기 >
        try {
            String savedApiKey = ApiKeyService.loadApiKey();
            keyField.setText(savedApiKey);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "API Key 불러오기 실패");
            return;
        }

        int result = JOptionPane.showConfirmDialog(this, keyField,"API_KEY 설정",
            JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE
        );

        if(result == JOptionPane.OK_OPTION){
            String apiKey = new String(keyField.getPassword()).trim();
            
            if (apiKey.isEmpty()) {
                JOptionPane.showMessageDialog(this, "API Key를 입력해주세요.");
                return;
            }

            try {
                ApiKeyService.saveApiKey(apiKey);
                apiKeyStatus();
                JOptionPane.showMessageDialog(this, "API Key 저장 완료");
            } catch(IOException e){
                JOptionPane.showMessageDialog(this, "API Key 저장 실패");
            }

        }
    }
    // - this : 현재 창 기준으로 출력
    // - 3번쨰 : 창 제목
    // - 마지막 : 이미지 출력 X
    // - keyField.getpassword() : char 형식으로 가지고 옴

    // < api 키 삭제 확인창 >
    private void showDeleteApiKeyDialog(){
        int result = JOptionPane.showConfirmDialog(this, "지정된 API KEY를 삭제하시겠습니까?", "API KEY 삭제", JOptionPane.YES_NO_OPTION);

        if(result == JOptionPane.YES_OPTION){
            try {
                ApiKeyService.deleteApiKey();
                apiKeyStatus();
                JOptionPane.showMessageDialog(this, "API key 삭제 완료");
            } catch(IOException e){
                JOptionPane.showMessageDialog(this, "API key 삭제 실패");
            }
        }
    }
}
