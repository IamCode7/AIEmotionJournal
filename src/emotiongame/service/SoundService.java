package emotiongame.service;

import javax.sound.sampled.*;

public class SoundService {

    // < 지금 나오고 있는 배경음악 >
    private static Clip bgm;
    private static String bgmPath;

    // < 효과음 한 번 재생 >
    public static void play(String path) {
        try {
            Clip clip = load(path);

            // < 소리가 끝나면 닫기 >
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });

            clip.start();

        } catch (Exception e) {
            System.out.println("효과음 재생 실패 : " + path);
        }
    }

    // < 배경음악 반복 재생 >
    public static void playBgm(String path) {

        // < 같은 음악이 이미 나오는 중이면 그대로 두기 >
        if (path.equals(bgmPath)) {
            return;
        }

        try {
            // < 다른 음악이 나오는 중이면 끄기 >
            if (bgm != null) {
                bgm.close();
            }

            bgm = load(path);
            bgm.loop(Clip.LOOP_CONTINUOUSLY);
            bgmPath = path;

        } catch (Exception e) {
            System.out.println("배경음악 재생 실패 : " + path);
        }
    }

    // < 소리 파일을 열어서 재생 준비 >
    private static Clip load(String path) throws Exception {
        Clip clip = AudioSystem.getClip();
        clip.open(AudioSystem.getAudioInputStream(SoundService.class.getResource(path)));
        return clip;
    }
}
