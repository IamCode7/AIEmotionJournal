package emotiongame.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import emotiongame.service.DiaryService;
import emotiongame.service.CharacterService;
import emotiongame.service.SoundService;
import java.io.IOException;
import java.net.URL;
import java.util.List;

public class CalendarPanel extends JPanel {

    private final DiaryService diaryService = new DiaryService();
    private final MainFrame frame;

    private YearMonth currentMonth = YearMonth.now();
    // - YearMonth : 자바 년도 관리 클래스
    // - YearMonth.now() : 연도와 월을 반환

    private JLabel monthLabel;
    private JPanel datePanel;

    // < 캘린더 전용 색상 >
    private static final Color SUNDAY_COLOR =
            new Color(190, 120, 112);

    private static final Color SATURDAY_COLOR =
            new Color(115, 141, 165);

    private static final Color WRITTEN_COLOR =
            new Color(221, 232, 213);

    public CalendarPanel(MainFrame frame) {

        this.frame = frame;
        setLayout(null);

        // < 전체 화면 배경색 설정 >
        setBackground(UIStyle.BACKGROUND);

        // < 캘린더 화면 제목 >
        JLabel title = new JLabel("감정 일기 캘린더");
        title.setBounds(140, 19, 392, 51);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.TEXT);
        add(title);

        // < 현재 연도와 월 표시 >
        monthLabel = new JLabel(
                currentMonth.getYear() + "년 " +
                currentMonth.getMonthValue() + "월"
        );
        // - getMonthValue : 월을 정수로 반환

        monthLabel.setBounds(140, 103, 392, 51);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        monthLabel.setFont(UIStyle.SUBTITLE_FONT);
        monthLabel.setForeground(UIStyle.TEXT);
        add(monthLabel);

        // < 이전 달 버튼 >
        JButton prevBtn = new RoundedButton(
                "<", UIStyle.SECONDARY, UIStyle.TEXT);

        prevBtn.setBounds(28, 103, 84, 51);
        add(prevBtn);

        // < 다음 달 버튼 >
        JButton nextBtn = new RoundedButton(
                ">", UIStyle.SECONDARY, UIStyle.TEXT);

        nextBtn.setBounds(560, 103, 84, 51);
        add(nextBtn);

        // < 이전 달 버튼 클릭 이벤트 >
        prevBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentMonth = currentMonth.minusMonths(1);
                updateCalendar();
            }
        });

        // < 다음 달 버튼 클릭 이벤트 >
        nextBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                currentMonth = currentMonth.plusMonths(1);
                updateCalendar();
            }
        });

        // < 요일 표시 패널 >
        JPanel weekPanel = new JPanel();
        weekPanel.setLayout(new GridLayout(1, 7, 7, 0));
        weekPanel.setBounds(28, 167, 616, 39);
        weekPanel.setOpaque(false);
        add(weekPanel);
        // - 패널 안에 패널을 만들어서 요일 표시 패널만 그리드 패널로!
        // - GridLayout : 행, 열, 가로 간격, 세로 간격
        // - setOpaque(false) : 패널의 기본 배경을 투명하게 설정

        // < 요일 배열 >
        String[] weekDays = {
                "일", "월", "화", "수", "목", "금", "토"
        };

        // < 요일을 패널에 추가 >
        for (int i = 0; i < weekDays.length; i++) {

            JLabel dayLabel = new JLabel(weekDays[i]);
            dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
            dayLabel.setFont(UIStyle.BUTTON_FONT);

            // < 일요일, 토요일 색상 구분 >
            if (i == 0) {
                dayLabel.setForeground(SUNDAY_COLOR);
            } else if (i == 6) {
                dayLabel.setForeground(SATURDAY_COLOR);
            } else {
                dayLabel.setForeground(UIStyle.TEXT);
            }

            weekPanel.add(dayLabel);
        }

        // < 날짜 표시 패널 >
        datePanel = new JPanel();
        datePanel.setLayout(new GridLayout(6, 7, 7, 6));
        datePanel.setBounds(28, 213, 616, 540);
        datePanel.setOpaque(false);
        add(datePanel);
        // - 그리드 레이아웃 : 6행 7열
        // - 날짜 카드 사이의 가로, 세로 간격은 각각 5px

        // < 홈으로 돌아가기 버튼 >
        JButton homeBtn = new RoundedButton(
                "홈", UIStyle.SECONDARY, UIStyle.TEXT);

        homeBtn.setBounds(28, 19, 98, 51);
        add(homeBtn);

        // < 홈 버튼 클릭 이벤트 >
        homeBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                frame.showStart();
            }
        });
    }

    // < 캘린더 화면 진입 시 갱신 >
    public void refreshCalendar() {

        currentMonth = YearMonth.now();
        updateCalendar();
    }

    // < 캘린더 날짜 갱신 >
    private void updateCalendar() {

        // < 연도와 월 갱신 >
        monthLabel.setText(
                currentMonth.getYear() + "년 " +
                currentMonth.getMonthValue() + "월"
        );

        // < 기존 날짜 컴포넌트 제거 >
        datePanel.removeAll();

        LocalDate firstDay = currentMonth.atDay(1);
        int startDay = firstDay.getDayOfWeek().getValue() % 7;
        int lastDay = currentMonth.lengthOfMonth();

        // < 오늘 날짜 가져오기 >
        LocalDate today = LocalDate.now();

        // < 시작 요일 이전에 빈칸 추가 >
        for (int i = 0; i < startDay; i++) {
            datePanel.add(new JLabel(""));
        }

        String userId = frame.getCurId();

        // < 날짜 추가 >
        for (int day = 1; day <= lastDay; day++) {

            // < 해당 날짜의 LocalDate 객체 생성 >
            LocalDate date = currentMonth.atDay(day);

            // < 오늘 날짜인지 확인 >
            boolean isToday = date.equals(today);

            // < 일기 존재 여부 확인 >
            boolean written = diaryService.hasDiary(userId, date);

            // < 날짜 카드 생성 >
            RoundedPanel dateCard =
                    createDateCard(isToday, written);

            // < 날짜 카드 내부 레이아웃 설정 >
            dateCard.setLayout(new BorderLayout());

            // < 카드 내부 여백 설정 >
            dateCard.setBorder(
                    BorderFactory.createEmptyBorder(4, 4, 4, 4));
            // - 위, 왼쪽, 아래, 오른쪽에 각각 3px의 여백 설정

            // < 날짜 라벨 생성 >
            JLabel dateLabel = new JLabel(String.valueOf(day));
            dateLabel.setHorizontalAlignment(SwingConstants.CENTER);
            dateLabel.setVerticalAlignment(SwingConstants.CENTER);
            dateLabel.setFont(UIStyle.SMALL_FONT);

            // < 날짜를 캐릭터 이미지 위에 표시 >
            dateLabel.setHorizontalTextPosition(SwingConstants.CENTER);
            dateLabel.setVerticalTextPosition(SwingConstants.TOP);
            dateLabel.setIconTextGap(3);
            // - setHorizontalTextPosition : 이미지 기준 글자의 가로 위치
            // - setVerticalTextPosition : 이미지 기준 글자의 세로 위치
            // - setIconTextGap : 이미지와 글자 사이의 간격

            // < 날짜별 글자색 설정 >
            if (date.getDayOfWeek() == DayOfWeek.SUNDAY) {
                dateLabel.setForeground(SUNDAY_COLOR);

            } else if (date.getDayOfWeek() == DayOfWeek.SATURDAY) {
                dateLabel.setForeground(SATURDAY_COLOR);

            } else {
                dateLabel.setForeground(UIStyle.TEXT);
            }

            // < 오늘 날짜 강조 표시 >
            if (isToday) {
                dateLabel.setFont(
                        UIStyle.SMALL_FONT.deriveFont(Font.BOLD));
            }
            // - deriveFont : 기존 글꼴의 속성을 변경한 새로운 Font 반환
            // - 오늘 날짜의 둥근 테두리는 createDateCard()에서 설정

            // < 일기가 존재하는 날짜 >
            if (written) {

                // < 마우스 커서 변경 >
                dateCard.setCursor(
                        Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                dateLabel.setCursor(
                        Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                // < 날짜 클릭 이벤트 >
                MouseAdapter diaryClick = new MouseAdapter() {

                    public void mouseClicked(MouseEvent e) {

                        try {

                            String content =
                                    diaryService.loadDiary(userId, date);

                            DayTimeline dialog =
                                    new DayTimeline(frame, date, content);

                            dialog.setVisible(true);

                        } catch (IOException ex) {

                            SoundService.play("/sounds/ui/error.wav");
                            JOptionPane.showMessageDialog(
                                    CalendarPanel.this,
                                    "일기를 불러오지 못했습니다."
                            );
                        }
                    }
                };

                // < 카드와 라벨 모두 클릭 가능하도록 설정 >
                dateCard.addMouseListener(diaryClick);
                dateLabel.addMouseListener(diaryClick);
                // - 동일한 MouseAdapter 객체를 두 컴포넌트에 등록
                // - 카드의 여백을 누르거나 날짜 라벨을 눌러도 일기 조회

                // < 캐릭터 이미지 표시 >
                try {

                    // 일기 내용 불러오기 -> 감각 정보 추출 -> 이미지 경로 계산
                    String content =
                            diaryService.loadDiary(userId, date);

                    List<String> emotions =
                            diaryService.extractEmotions(content);

                    String imagePath =
                            CharacterService.getCharacterPath(emotions);

                    URL imageUrl =
                            getClass().getResource(imagePath);

                    if (imageUrl != null) {

                        ImageIcon imageIcon = new ImageIcon(imageUrl);
                        Image image = imageIcon.getImage();

                        Image scaledImage = image.getScaledInstance(
                                46, 46, Image.SCALE_REPLICATE
                        );

                        dateLabel.setIcon(new ImageIcon(scaledImage));

                    } else {

                        dateLabel.setToolTipText(
                                "캐릭터 이미지가 없습니다.");
                    }

                } catch (IOException | IllegalStateException e) {

                    dateLabel.setToolTipText(
                            "캐릭터 이미지를 불러오지 못했습니다.");

                    System.out.println(e.getMessage());
                }
            }

            // < 날짜 라벨을 날짜 카드에 추가 >
            dateCard.add(dateLabel, BorderLayout.CENTER);
            // - BorderLayout.CENTER : 패널의 중앙 영역에 컴포넌트 배치

            // < 날짜 카드를 날짜 패널에 추가 >
            datePanel.add(dateCard);
        }

        // - getPredefinedCursor : 자바에 미리 저장된 커서 모양
        // - CalendarPanel.this : mouseAdapt라는 익명 클래스 안에 있기 때문에 클래스 명을 써줘야함
        // - IOException : 파일 오류
        // - IllegalStateException : 감정 개수 오류

        // < 나머지 빈칸 추가 >
        for (int i = startDay + lastDay; i < 42; i++) {
            datePanel.add(new JLabel(""));
        }
        // - 6행 7열이므로 42

        datePanel.revalidate();
        datePanel.repaint();
    }

    // - firstDay = currentMonth(2026-12).atDay(1) => 2026-12-01
    // - 자바에서 월요일은 1 근데 우리는 일요일 부터 시작하므로 %7
    // - lastDay : 달의 날짜 수( 마지막 날 )
    // - revalidate : 재계산
    // - repaint : 다시 패널에 그림을 그림
    // - valueof : 숫자 -> 문자형

    // < 날짜 카드 생성 >
    private RoundedPanel createDateCard(
            boolean isToday, boolean written) {

        // < 일기 작성 여부에 따라 배경색 결정 >
        Color background;

        if (written) {
            background = WRITTEN_COLOR;
        } else {
            background = UIStyle.CARD_BACKGROUND;
        }

        // < 둥근 날짜 카드 생성 >
        RoundedPanel dateCard = new RoundedPanel(background) {

            // < RoundedPanel의 그리기 메서드 재정의 >
            @Override
            protected void paintComponent(Graphics g) {

                // < 기존 RoundedPanel 그리기 >
                super.paintComponent(g);
                // - RoundedPanel.java의 paintComponent() 호출
                // - 기존 둥근 배경과 테두리를 먼저 그림

                // < 오늘 날짜라면 테두리 강조 >
                if (isToday) {

                    Graphics2D g2 = (Graphics2D) g.create();

                    // < 안티앨리어싱 설정 >
                    g2.setRenderingHint(
                            RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON
                    );

                    // < 오늘 날짜 테두리 색상 설정 >
                    g2.setColor(UIStyle.PRIMARY);

                    // < 테두리 두께 설정 >
                    g2.setStroke(new BasicStroke(2));
                    // - BasicStroke(2) : 선의 두께를 2px로 설정

                    // < 둥근 테두리 그리기 >
                    g2.drawRoundRect(
                            1, 1,
                            getWidth() - 3,
                            getHeight() - 3,
                            20, 20
                    );
                    // - 테두리가 컴포넌트 영역 밖으로 잘리지 않도록 좌표 조정

                    // < 그래픽 자원 해제 >
                    g2.dispose();
                }
            }
        };
        // - 익명 클래스 : 별도의 클래스 파일 없이 상속 및 메서드 재정의

        return dateCard;
    }
}