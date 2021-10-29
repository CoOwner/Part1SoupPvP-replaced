package rip.mine.brawl.scoreboard;

import lombok.Getter;
import rip.mine.brawl.Brawl;

import java.util.concurrent.TimeUnit;

public class ScoreboardAnimation implements Runnable {

    private final String[] mediaUrls;
    private long mediaTime;
    private int mediaCounter;

    @Getter
    private String mediaShow;

    private final long mainNameTime, fastAnimationTime, mediaChangeTime;

    private final StringBuilder scoreboardAnimationBuilder = new StringBuilder();
    private final String scoreboardTitle;
    private final char[] titleCharArray;

    private final String firstColour, secondColour, thirdColour;

    @Getter
    private String displayTitle;

    private final int size;

    private String newTitle;
    private int colorCounter = 0;
    private int changeColours = 0;

    private long time;
    private long changeOldNewAnimationTime = 0L;

    private boolean fastChangeAnimation = false;
    private boolean fullColor = false;

    public ScoreboardAnimation(Brawl plugin, long executeTime) {
        this.mediaUrls = new String[] {
                "mine.rip",
                "mine.rip/discord",
                "@PlayMineRIP",
                "store.mine.rip"
        };

        this.mediaShow = this.mediaUrls[0];

        // times
        this.mainNameTime = 10_000L; // 10 seconds
        this.fastAnimationTime = 700L; // 0.7 second
        this.mediaChangeTime = 5_000L; // 5 seconds
        this.mediaTime = System.currentTimeMillis() + this.mediaChangeTime;
        this.time = System.currentTimeMillis() + this.mainNameTime;

        // title
        this.scoreboardTitle = "BRAWL";
        this.titleCharArray = this.scoreboardTitle.toCharArray();

        // colours
        this.firstColour = "&6&l";
        this.secondColour = "&e&l";
        this.thirdColour = "&8&l";

        this.displayTitle = this.firstColour + this.scoreboardTitle;
        this.newTitle = this.scoreboardTitle;
        this.size = this.scoreboardTitle.length();

        plugin.getServer().getScheduler().runTaskTimerAsynchronously(plugin, this, executeTime, executeTime);
    }

    @Override
    public void run() {
        String oldTitle;

        if(System.currentTimeMillis() > this.time) {
            oldTitle = this.newTitle;

            if(this.fastChangeAnimation) {
                if(this.changeColours >= 3) {
                    this.changeColours = 0;
                    this.time = System.currentTimeMillis() + this.mainNameTime;
                    this.fastChangeAnimation = false;
                    return;
                }

                if(System.currentTimeMillis() > this.changeOldNewAnimationTime) {
                    this.newTitle = (this.changeColours % 2 == 0 ? this.firstColour : this.thirdColour) + this.scoreboardTitle;

                    this.changeOldNewAnimationTime = System.currentTimeMillis() + this.fastAnimationTime;
                    this.changeColours++;
                }
            } else {
                if(this.fullColor) {
                    if(this.colorCounter >= this.size) {
                        this.colorCounter = 0;
                        this.fullColor = false;
                        this.fastChangeAnimation = true;
                        this.changeOldNewAnimationTime = System.currentTimeMillis() + this.fastAnimationTime;

                        this.newTitle = this.thirdColour + this.scoreboardTitle;
                    } else {
                        int i = 0;
                        boolean putLastColor = false;
                        boolean putFirstColor = false;

                        String color;

                        while (i < this.titleCharArray.length) {
                            if(this.colorCounter == i) {
                                color = this.firstColour;
                            } else if(this.colorCounter > i) {
                                if(!putFirstColor) {
                                    color = this.thirdColour;
                                    putFirstColor = true;
                                } else {
                                    color = "";
                                }
                            } else if(!putLastColor) {
                                putLastColor = true;

                                color = this.secondColour;
                            } else {
                                color = "";
                            }

                            this.scoreboardAnimationBuilder
                                    .append(color)
                                    .append(this.titleCharArray[i]);

                            i++;
                        }

                        this.newTitle = this.scoreboardAnimationBuilder.toString();
                        this.colorCounter++;

                        this.scoreboardAnimationBuilder.setLength(0); // reset builder
                    }
                } else {
                    this.newTitle = this.secondColour + this.scoreboardTitle;
                    this.fullColor = true;
                }
            }
        } else {
            oldTitle = this.newTitle;
            this.newTitle = this.firstColour + this.scoreboardTitle;
        }

        if(!oldTitle.equals(this.newTitle)) {
            this.displayTitle = this.newTitle;
        }

        if(System.currentTimeMillis() > this.mediaTime) {
            this.mediaShow = this.mediaUrls[this.mediaCounter++ % this.mediaUrls.length];
            this.mediaTime = System.currentTimeMillis() + this.mediaChangeTime;
        }
    }
}
