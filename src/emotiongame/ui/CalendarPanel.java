package emotiongame.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import emotiongame.service.DiaryService;
import emotiongame.service.CharacterService;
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

    public CalendarPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(null);

        // < 캘린더 화면 제목 >
        JLabel title = new JLabel("감정 일기 캘린더");
        title.setBounds(100, 30, 300, 40);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        add(title);

        // < 현재 연도와 월 표시 >
        monthLabel = new JLabel(
            currentMonth.getYear() + "년 " +
            currentMonth.getMonthValue() + "월"
        );
        // - getMonthValue : 월을 정수로 반환

        monthLabel.setBounds(100, 90, 300, 40);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        add(monthLabel);

        // < 이전 달 버튼 >
        JButton prevBtn = new JButton("<");
        prevBtn.setBounds(25, 90, 60, 40);
        add(prevBtn);

        // < 다음 달 버튼 >
        JButton nextBtn = new JButton(">");
        nextBtn.setBounds(415, 90, 60, 40);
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
        weekPanel.setLayout(new GridLayout(1, 7));
        weekPanel.setBounds(25, 150, 450, 40);
        add(weekPanel);
        // - 패널 안에 패널을 만들어서 요일 표시 패널만 그리드 패널로!

        // < 요일 배열 >
        String[] weekDays = {
            "일", "월", "화", "수", "목", "금", "토"
        };

        // < 요일을 패널에 추가 >
        for (String day : weekDays) {
            JLabel dayLabel = new JLabel(day);
            dayLabel.setHorizontalAlignment(SwingConstants.CENTER);
            weekPanel.add(dayLabel);
        }

        // < 날짜 표시 패널 >
        datePanel = new JPanel();
        datePanel.setLayout(new GridLayout(6, 7));
        datePanel.setBounds(25, 190, 450, 420);
        add(datePanel);
        // - 그리드 레이아웃 : 6행 7열

        // < 홈으로 돌아가기 버튼 >
        JButton homeBtn = new JButton("홈");
        homeBtn.setBounds(10, 10, 70, 40);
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

    private void updateCalendar() {

        // < 연도와 월 갱신 >
        monthLabel.setText(
            currentMonth.getYear() + "년 " +
            currentMonth.getMonthValue() + "월"
        );

        datePanel.removeAll();
        LocalDate firstDay = currentMonth.atDay(1);
        int startDay = firstDay.getDayOfWeek().getValue() % 7;
        int lastDay = currentMonth.lengthOfMonth();
        
        // < 시작 요일 이전에 빈칸 추가 >
        for (int i = 0; i < startDay; i++) {
            datePanel.add(new JLabel(""));
        }

        String userId = frame.getCurId();

        // < 날짜 추가 >
        for (int day = 1; day <= lastDay; day++) {
            JLabel dateLabel = new JLabel(String.valueOf(day));
            dateLabel.setHorizontalAlignment(SwingConstants.CENTER);

            // < 해당 날짜의 LocalDate 객체 생성 >
            LocalDate date = currentMonth.atDay(day);

            // < 오늘 날짜 강조 표시 >
            if(date.equals(LocalDate.now())){
                dateLabel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 2));
            }

            // < 일기 존재 여부 확인 >
            if (diaryService.hasDiary(userId, date)) {
                
                // < 마우스 커서 변경 >
                dateLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                // < 날짜 클릭 이벤트 >
                dateLabel.addMouseListener(new MouseAdapter() {
                    public void mouseClicked(MouseEvent e) {
                        try {
                            String content = diaryService.loadDiary(userId, date);
                            DayTimeline dialog = new DayTimeline(frame, date, content);
                            dialog.setVisible(true);
                        } catch(IOException ex) {
                            JOptionPane.showMessageDialog(CalendarPanel.this,"일기를 불러오지 못했습니다.");
                        }
                    }
                });

                // < 캐릭터 이미지 표시 >
                try {
                    // 일기 내용 불러오기 -> 감각 정보 추출 -> 이미지 경로 계산
                    String content = diaryService.loadDiary(userId, date);
                    List<String> emotions = diaryService.extractEmotions(content);
                    String imagePath = CharacterService.getCharacterPath(emotions);
                    URL imageUrl = getClass().getResource(imagePath);

                    if (imageUrl != null) {
                        ImageIcon imageIcon = new ImageIcon(imageUrl);
                        Image image = imageIcon.getImage();
                        Image scaledImage = image.getScaledInstance(
                            45, 45, Image.SCALE_REPLICATE
                        );
                        dateLabel.setIcon(new ImageIcon(scaledImage));
                        dateLabel.setHorizontalTextPosition(SwingConstants.CENTER);
                        dateLabel.setVerticalTextPosition(SwingConstants.CENTER);
                    } else {
                        dateLabel.setForeground(Color.GREEN);
                    }
                } catch (IOException | IllegalStateException e) {
                    dateLabel.setForeground(Color.GREEN);
                    System.out.println(e.getMessage());
                }
            }
            datePanel.add(dateLabel); 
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
}