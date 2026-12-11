package com.example.brilliantchess;

public class ChessGame {
    private String id;
    private String opponentName;
    private String myColor;
    private String result;
    private String timeControl;
    private int myRating;
    private int opponentRating;
    private int myRatingChange;
    private int opponentRatingChange;
    private String myTitle;
    private String opponentTitle;

    public ChessGame(String opponentName, String myColor, String result, String timeControl,
                     int myRating, int opponentRating, int myRatingChange, int opponentRatingChange,
                     String myTitle, String opponentTitle) {
        this.opponentName = opponentName;
        this.myColor = myColor;
        this.result = result;
        this.timeControl = timeControl;
        this.myRating = myRating;
        this.opponentRating = opponentRating;
        this.myRatingChange = myRatingChange;
        this.opponentRatingChange = opponentRatingChange;
        this.myTitle = myTitle;
        this.opponentTitle = opponentTitle;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getOpponentName() {
        return opponentName;
    }

    public String getMyColor() {
        return myColor;
    }

    public String getResult() {
        return result;
    }

    public String getTimeControl() {
        return timeControl;
    }

    public int getMyRating() {
        return myRating;
    }

    public int getOpponentRating() {
        return opponentRating;
    }

    public int getMyRatingChange() {
        return myRatingChange;
    }

    public int getOpponentRatingChange() {
        return opponentRatingChange;
    }

    public String getMyTitle() {
        return myTitle;
    }

    public String getOpponentTitle() {
        return opponentTitle;
    }

    public String getOpponentText() {
        if (opponentTitle != null && !opponentTitle.equals("None")) {
            return opponentTitle + " " + opponentName + " (" + opponentRating + ")";
        }
        return opponentName + " (" + opponentRating + ")";
    }

    public String getInfoText() {
        String myText = String.valueOf(myRating);
        if (myTitle != null && !myTitle.equals("None")) {
            myText = myTitle + " " + myRating;
        }
        return myColor + " | " + timeControl + " | Me: " + myText;
    }

    public String getResultText() {
        String change = myRatingChange > 0 ? "+" + myRatingChange : String.valueOf(myRatingChange);
        return result + " (" + change + ")";
    }
}