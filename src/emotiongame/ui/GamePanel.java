package emotiongame.ui;

import emotiongame.service.DiaryService;
import java.io.IOException;
import emotiongame.model.EmotionResult;
import emotiongame.service.AIEmotionAnalyzer;
import emotiongame.service.CharacterService;
import emotiongame.service.CollectionService;

import java.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import emotiongame.service.SoundService;

// < 게임 화면 - 패널 >
public class GamePanel extends JPanel {

        private Random random = new Random();

        private String[] questions = new String[3];
        // < 현재 칸 번호 >
        private int qListNumber = 0;
        // < 제출한 답변이 쌓임 >
        private ArrayList<String> answers = new ArrayList<String>();
        // < 일기 저장을 맡은 객체 >
        private final DiaryService diaryService = new DiaryService();
        // < 캐릭터 등록을 맡은 객체 >
        private final CollectionService collectionService = new CollectionService();

        private JLabel imageLabel;

        // < 질문 진행 현황 라벨 >
        private JLabel progressLabel;
        // < AI 가 고른 감정이 쌓이는 목록 >
        private ArrayList<String> emotions = new ArrayList<String>();

        // < 질문 리스트 >
        private String[] questionsPart01 = {
                "오늘 하루를 한 문장으로 표현한다면?",
                "오늘은 평소와 비교했을 때 어떤 하루였나요?",
                "오늘 하루의 시작과 끝은 어떻게 달랐나요?"
        };

        private String[] questionsPart02 = {
                "오늘 가장 기억에 남는 일은 무엇인가요?",
                "오늘 누군가와 나눈 대화 중 인상 깊었던 것이 있나요?",
                "오늘 예상하지 못했던 일이 있었나요?"
        };

        private String[] questionsPart03 = {
                "지금 마음속에서 가장 크게 느껴지는 감정은 무엇인가요?",
                "오늘 가장 오래 지속된 감정은 무엇인가요?",
                "오늘 표현하지 못하고 마음속에 남겨둔 감정이 있나요?"
        };

    public GamePanel(MainFrame frame) {

        setLayout(null);
        setBackground(UIStyle.BACKGROUND);

        // < 게임 화면 제목 >
        JLabel title = new JLabel("오늘의 감정일기");
        title.setBounds(182, 19, 364, 51);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(UIStyle.SUBTITLE_FONT);
        title.setForeground(UIStyle.TEXT);
        add(title);

        // < 질문 진행 현황 >
        progressLabel = new JLabel();
        progressLabel.setBounds(56, 77, 560, 32);
        progressLabel.setHorizontalAlignment(SwingConstants.CENTER);
        progressLabel.setFont(UIStyle.SMALL_FONT);
        progressLabel.setForeground(UIStyle.SUBTEXT);
        add(progressLabel);

        // < 캐릭터 이미지 패널 >
        RoundedPanel characterPanel = new RoundedPanel(UIStyle.CARD_BACKGROUND);

        characterPanel.setLayout(null);
        characterPanel.setBounds(56, 116, 560, 283);
        add(characterPanel);

        // < 기본 알 이미지 >
        imageLabel = new JLabel();
        imageLabel.setBounds(145, 6, 270, 270);
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        characterPanel.add(imageLabel);

        changeImage("/images/basicEgg/egg.png");

        // < 질문 카드 패널 >
        RoundedPanel questionPanel = new RoundedPanel(UIStyle.CARD_BACKGROUND);

        questionPanel.setLayout(null);
        questionPanel.setBounds(56, 414, 560, 93);
        add(questionPanel);

        // < 각 파트별 랜덤 질문 뽑기 >
        selectRandomQuestions();

        // < 질문 라벨 >
        JLabel question = new JLabel();
        question.setBounds(21, 10, 518, 72);
        question.setHorizontalAlignment(SwingConstants.CENTER);
        question.setFont(UIStyle.BODY_FONT);
        question.setForeground(UIStyle.TEXT);

        questionPanel.add(question);

        // < 첫 번째 질문 및 진행 현황 표시 >
        updateQuestion(question);

        // < 답변 입력창 >
        JTextArea answerArea = new JTextArea();

        // < 자동 줄바꿈 설정 >
        answerArea.setLineWrap(true);
        answerArea.setWrapStyleWord(true);

        // < 공통 입력창 디자인 적용 >
        UIStyle.styleTextInput(answerArea);

        // < 입력창 내부 여백 설정 >
        answerArea.setBorder(
                BorderFactory.createEmptyBorder(10, 17, 10, 17));

        // < 답변 입력창 스크롤 >
        JScrollPane answerScroll = new JScrollPane(
                answerArea,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        answerScroll.setBounds(56, 525, 560, 167);

        answerScroll.setBorder(
                BorderFactory.createLineBorder(UIStyle.BORDER));

        add(answerScroll);

        // < 홈으로 이동 버튼 >
        JButton homeButton = new RoundedButton("홈으로", UIStyle.SECONDARY, UIStyle.TEXT);

        homeButton.setBounds(28, 19, 140, 51);
        add(homeButton);

        // < 홈으로 이동 버튼 클릭 이벤트 >
        homeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        GamePanel.this,
                        "홈으로 이동하면 지금까지 작성한 내용이 사라집니다.\n홈으로 이동하시겠습니까?",
                        "일기 작성 취소",
                        JOptionPane.OK_CANCEL_OPTION
                );

                // < 중간에 나갈 시 >
                if (result == JOptionPane.OK_OPTION) {
                    resetGame(question, answerArea);
                    frame.showStart();
                }
            }
        });

        // < 답변 제출 버튼 >
        JButton submitButton = new RoundedButton(
                "답변 제출",
                UIStyle.PRIMARY,
                UIStyle.PRIMARY_TEXT
        );

        submitButton.setBounds(91, 714, 490, 62);
        add(submitButton);

        // < 답변 제출 버튼 클릭 이벤트 >
        submitButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {

                String userId = frame.getCurId();

                // < 로그인 여부 확인 >
                if (userId == null) {
                        SoundService.play("/sounds/ui/error.wav");
                        JOptionPane.showMessageDialog(
                        GamePanel.this,
                        "먼저 로그인해 주세요."
                        );
                        return;
                }

                // < 사용자 답변 가져오기 >
                String answer = answerArea.getText().trim();

                // < 답변 입력 여부 확인 >
                if (answer.isEmpty()) {

                    SoundService.play("/sounds/ui/error.wav");
                    JOptionPane.showMessageDialog(
                            GamePanel.this,
                            "답변을 입력해 주세요"
                    );

                    return;
                }

                // < 사용자의 답변을 출력하는 텍스트 창 >
                JTextArea previewArea = new JTextArea(answer);

                previewArea.setEditable(false);
                previewArea.setLineWrap(true);
                previewArea.setWrapStyleWord(true);

                // < 사용자 답변 출력 텍스트 창에 스크롤 붙이기 >
                JScrollPane preBar = new JScrollPane(
                        previewArea,
                        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
                );

                // < 텍스트 창 크기 설정 >
                preBar.setPreferredSize(new Dimension(504, 231));
                // - 팝업 안 자리기 때문에 Dimension을 사용함

                // < 사용자 답변 확인 팝업 >
                int result = JOptionPane.showConfirmDialog(
                        GamePanel.this,
                        new Object[]{
                                "작성한 일기:",
                                preBar,
                                "제출하시겠습니까?"
                        },
                        "답변 확인",
                        JOptionPane.OK_CANCEL_OPTION
                );

                // < 답변 제출을 확인한 경우 >
                if (result == JOptionPane.OK_OPTION) {

                        // < 답변 제출 버튼 비활성화 >
                        submitButton.setEnabled(false);

                        // < AI 분석 중 문구 표시 >
                        submitButton.setText("AI 감정 분석 중...");

                        // < 홈 버튼 비활성화 >
                        homeButton.setEnabled(false);

                        // < 답변 입력창 수정 방지 >
                        answerArea.setEditable(false);

                        // < 백그라운드 작업 정의 >
                        SwingWorker<EmotionResult, Void> worker = new SwingWorker<EmotionResult, Void>() {
                                // - EmotionResult : 일이 끝나고 결과물을 돌려줄 자료형

                        // < 별도 스레드에서 AI 작업 호출 >
                        @Override
                        protected EmotionResult doInBackground() throws Exception {

                        // < AI 분석 객체 생성 >
                        AIEmotionAnalyzer analyzer = new AIEmotionAnalyzer();

                        // < 사용자 답변 분석 >
                        return analyzer.analyze(userId, answer);
                        }

                        // < AI 분석 완료 후 처리 >
                        protected void done() {

                        try {

                                // < AI 분석 결과 가져오기 >
                                EmotionResult aiResult = get();

                                String emotion =
                                        aiResult.getMainEmotion();

                                // < 캐릭터 이미지 경로 생성 >
                                String imagePath =
                                        CharacterService.getCharacterPath(
                                                emotions, emotion);

                                // < 이미지 파일 존재 여부 확인 >
                                if (getClass().getResource(imagePath) == null) {
                                        throw new IllegalStateException("이미지 파일을 찾을 수 없습니다.");
                                }
                                // 이미지 파일이 없을 때 -> catch로 잡힘

                                // < 마지막 질문이라면 일기 저장 > -> 앞 감정들을 하나씩 저장
                                if (answers.size() + 1 == questions.length) {

                                StringBuilder content = new StringBuilder();
                                // SwingBuilder : 글자를 이어붙일 때 쓰는 클래스

                                    // < 기존 질문과 답변 및 감정 추가 1~2 번째 질문 이어 붙임 >
                                        for (int i = 0; i < answers.size(); i++) {
                                        content.append(questions[i])
                                                .append("\n")
                                                .append(answers.get(i))
                                                .append("\n")
                                                .append("감정: ")
                                                .append(emotions.get(i))
                                                .append("\n\n");
                                        }

                                    // < 현재 질문과 답변 및 감정 추가  3번째 질문(마지막 질문) 이어 붙임 >
                                        content.append(questions[qListNumber])
                                                .append("\n")
                                                .append(answer)
                                                .append("\n")
                                                .append("감정: ")
                                                .append(emotion)
                                                .append("\n\n");

                                    // < 일기 파일 저장 >
                                        diaryService.saveDiary(userId, content.toString());
                                }

                                // < 답변 및 감정 누적 >
                                answers.add(answer);

                                emotions.add(emotion);

                                // < 캐릭터 이미지 변경 >
                                changeImage(imagePath);

                                // < 성장 단계 효과음 재생 >
                                String[] stages = {"baby", "growth", "adult"};
                                SoundService.play("/sounds/stage/" + stages[emotions.size() - 1] + ".wav");

                                // < 캐릭터 컬렉션 등록 >
                                try {
                                        boolean isNew = collectionService.unlockCharacter(userId, imagePath);

                                        // < 처음 얻은 캐릭터면 효과음 재생 >
                                        if (isNew) {
                                                SoundService.play("/sounds/ui/new_character.wav");
                                        }
                                } catch (IOException ex) {
                                        SoundService.play("/sounds/ui/error.wav");
                                        JOptionPane.showMessageDialog(GamePanel.this,"캐릭터 컬렉션 저장에 실패했습니다.");
                                }
                                // unlockCharacter : 컬렉션에 얻은것 기록

                                // < AI 감정 분석 결과 표시 >
                                JOptionPane.showMessageDialog(
                                        GamePanel.this,
                                        "AI가 분석한 감정은 "
                                                + aiResult.getMainEmotion()
                                                + "입니다!",
                                        "AI 감정 분석 결과",
                                        JOptionPane.INFORMATION_MESSAGE
                                );

                                System.out.println("누적 감정 : " + emotions);

                                // < 다음 질문 인덱스로 이동 >
                                qListNumber++;

                                // < 아직 남은 질문이 있는 경우 >
                                if (qListNumber < questions.length) {

                                        // < 다음 질문 및 진행 현황 표시 >
                                        updateQuestion(question);

                                        // < 답변 입력창 초기화 >
                                        answerArea.setText("");

                                } else {
                                        // < 모든 질문 작성 완료 >
                                        SoundService.play("/sounds/ui/success.wav");
                                        JOptionPane.showMessageDialog(
                                                GamePanel.this,
                                                "일기를 저장했어요!"
                                        );

                                        // < 게임 초기화 >
                                        resetGame(question, answerArea);

                                        // < 홈 화면으로 이동 >
                                        frame.showStart();
                                }

                                } catch (IOException e) {
                                // < 일기 파일 저장 실패 >
                                SoundService.play("/sounds/ui/error.wav");
                                JOptionPane.showMessageDialog(
                                        GamePanel.this,
                                        "일기 저장에 실패했습니다. 다시 제출해 주세요."
                                );

                                } catch (Exception ex) {

                                // < 예외의 실제 원인 가져오기 >
                                Throwable cause = ex.getCause() != null
                                        ? ex.getCause()
                                        : ex;

                                SoundService.play("/sounds/ui/error.wav");
                                JOptionPane.showMessageDialog(
                                        GamePanel.this,
                                        "AI 분석에 실패했습니다.\n"
                                                + cause.getMessage(),
                                        "오류",
                                        JOptionPane.ERROR_MESSAGE
                                );

                                } finally {
                                // < 답변 제출 버튼 문구 복구 >
                                submitButton.setText("답변 제출");

                                // < 버튼 및 입력창 다시 활성화 >
                                submitButton.setEnabled(true);
                                homeButton.setEnabled(true);
                                answerArea.setEditable(true);

                                System.out.println("done 메서드 종료");
                                }
                        }
                    };

                    // < 백그라운드 작업 실행 >
                    worker.execute();
                }
            }
        });
    }

    // < 게임 상태 초기화 >
    private void resetGame(JLabel question, JTextArea answerArea) {

        answers.clear();
        emotions.clear();

        // < 기본 알 이미지로 변경 >
        changeImage("/images/basicEgg/egg.png");

        // < 질문 인덱스 초기화 >
        qListNumber = 0;

        // < 랜덤 질문 다시 선택 >
        selectRandomQuestions();

        // < 질문 및 진행 현황 초기화 >
        updateQuestion(question);

        // < 답변 입력창 초기화 >
        answerArea.setText("");
    }

    // < 질문 및 진행 현황 갱신 >
    private void updateQuestion(JLabel question) {

        // < HTML을 이용한 질문 자동 줄바꿈 >
        question.setText(
                "<html><div align='center'>"
                        + questions[qListNumber]
                        + "</div></html>"
        );
        // html 을 쓰는 이유 라벨은 글자가 길면 짤리기 때문에

        // < 현재 질문 진행 현황 표시 >
        progressLabel.setText(
                "질문 " + (qListNumber + 1)
                        + " / " + questions.length
        );
    }

    // < 각 파트별 랜덤으로 질문 가져오기 >
    private void selectRandomQuestions() {

        questions[0] =
                questionsPart01[random.nextInt(questionsPart01.length)];

        questions[1] =
                questionsPart02[random.nextInt(questionsPart02.length)];

        questions[2] =
                questionsPart03[random.nextInt(questionsPart03.length)];
    }

        // < 이미지 경로 받아서 화면에 표시 >
        private void changeImage(String Path) {

                URL imageUrl = getClass().getResource(Path);

                if (imageUrl == null) {
                        throw new IllegalStateException("이미지 파일을 찾을 수 없어요 ㅜㅜ" + Path);
                }

                // < 이미지 불러오기 >
                ImageIcon imageIcon = new ImageIcon(imageUrl);

                Image image = imageIcon.getImage();

                // < 이미지 크기 조절 >
                Image scaledImage = image.getScaledInstance( 270, 270, Image.SCALE_REPLICATE );

                // < 캐릭터 이미지 변경 >
                imageLabel.setIcon(new ImageIcon(scaledImage));
        }
}