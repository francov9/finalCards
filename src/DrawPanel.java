import java.awt.*;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import java.util.ArrayList;
import java.util.Objects;

class DrawPanel extends JPanel implements MouseListener {

    private Deck d;
    private Card[][] cards;
    private ArrayList<Card> selectedCards = new ArrayList<>();
    private boolean royals = false;
    private Rectangle removeButton = new Rectangle(300, 10, 100, 50);
    private Rectangle resetButton = new Rectangle(110, 300, 100, 50);
    private boolean gameOver = false;
    private boolean isWon = false;

    public DrawPanel() {
        cards = new Card[3][3];
        d = new Deck();
        for (int r = 0; r < cards.length; r++) {
            for (int c = 0; c < cards.length; c++) {
                cards[r][c] = d.getRandomCard();
            }
        }
        this.addMouseListener(this);
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        //won
        boolean cardsEmpty = true;
        for(int r = 0; r < cards[0].length; r++){
            for(int c = 0; c < cards.length; c++){
                if(!Objects.equals(cards[r][c].getImageFileName(), "card_back.png")){
                   cardsEmpty = false;
                }
            }
        }
        if(d.getDeck().isEmpty() && cardsEmpty){
            g.drawString("you won", 200, 200);
            return;
        }
        //horrible game over logic. I should really abstract anything but whatevcer
        Card[] cardsArray = new Card[9];
        for(int r = 0; r < 3; r ++){
            for(int c = 0; c< 3; c++){
                cardsArray[3*r + c] = cards[r][c];
            }
        }
        boolean possible = isPossible(cardsArray);
        gameOver = !possible;
        //generating game over Str
        if(gameOver){
            g.setColor(Color.black);
            g.drawString("game over",  200, 200);
        }
        //displaying cards
        int x = 50;
        int y = 10;
        for (int r = 0; r < cards.length; r++) {
            for (int c = 0; c < cards.length; c++) {
                g.drawImage(cards[r][c].getImage(), x, y, null);
                Rectangle cardHitBox = new Rectangle(x, y, cards[r][c].getImage().getWidth(), cards[r][c].getImage().getHeight());
                cards[r][c].setHitbox(cardHitBox);
                if (selectedCards.contains(cards[r][c])) {
                    g.setColor(Color.green);
                    g.drawRect(x, y, (int)cardHitBox.getWidth(), (int)cardHitBox.getHeight());
                }
                x += 80;
            }
            y += 100;
            x = 50;
        }
        // remove cards Button
        g.setColor(Color.lightGray);
        g.fillRect(removeButton.x, removeButton.y, removeButton.width, removeButton.height);
        g.setColor(Color.black);
        g.drawString("Check Sum", 310, 40);

        //card counter
        g.drawString("Number of cards left: " + d.getDeck().size(), x, y + 100);

        //play again button
        g.setColor(Color.lightGray);
        g.fillRect(resetButton.x, resetButton.y, resetButton.width, resetButton.height);
        g.setColor(Color.black);
        g.drawString("Play Again", resetButton.x + 10, resetButton.y + 25);
    }

    private static boolean isPossible(Card[] cardsArray) {
        boolean possible = false;
        for(Card a : cardsArray){
            for(Card b: cardsArray){
                for(Card c : cardsArray){
                    if(a.getIntValue() + b.getIntValue() + c.getIntValue() == 11 || a.getIntValue() + b.getIntValue() + c.getIntValue() > 100){
                        possible = true;
                    }
                    if(b.getIntValue() + c.getIntValue() == 11 || b.getIntValue() + c.getIntValue() > 100){
                        possible = true;
                    }
                }
            }
        }
        return possible;
    }

    public void mousePressed(MouseEvent e) {
        Point p = e.getPoint();
        int mouseButton = e.getButton();
        if(!gameOver || !isWon){
            //checking if clicking card
            for (int r = 0; r < cards.length; r++) {
                for (int c = 0; c < cards.length; c++) {
                    if (mouseButton == 3) {
                        if (cards[r][c].getHitbox().contains(p) && !selectedCards.contains(cards[r][c])) {
                            System.out.println(cards[r][c].getImageFileName());
                            selectedCards.add(cards[r][c]);
                            if(cards[r][c].getIntValue() == 100){
                                royals = true;
                            }
                        }else if(cards[r][c].getHitbox().contains(p)){
                            selectedCards.remove(cards[r][c]);
                        }
                    }
                }
            }

            //checking if clicking removeButton
            int sum = 0;
            if(removeButton.contains(p) && mouseButton == 1){
                if(selectedCards.size() > 3){
                    royals = false;
                    selectedCards.clear();
                    return;
                }
                if(royals){
                    for(Card card : selectedCards){
                        sum += card.getIntValue();
                    }
                    if(sum == 100*selectedCards.size()) {
                        for (int r = 0; r < cards.length; r++) {
                            for (int c = 0; c < cards.length; c++) {
                                if (selectedCards.contains(cards[r][c])) {
                                    if(d.getDeck().isEmpty()){
                                        cards[r][c].flipCard();
                                    }else{
                                        cards[r][c] = d.getRandomCard();
                                    }
                                }
                            }
                        }
                    }else{
                        royals = false;
                        selectedCards.clear();
                        return;
                    }
                }
                for(Card card : selectedCards){
                    sum += card.getIntValue();
                }
                if(sum == 11){
                    for (int r = 0; r < cards.length; r++) {
                        for (int c = 0; c < cards.length; c++) {
                            if (selectedCards.contains(cards[r][c])) {
                                if(d.getDeck().isEmpty()){
                                    cards[r][c].flipCard();
                                }else{
                                    cards[r][c] = d.getRandomCard();
                                }
                            }
                        }
                    }
                }
                royals = false;
                selectedCards.clear();
            }
        }
        //checking if clicking resetButton
        if(resetButton.contains(p) && mouseButton == 1){
            selectedCards.clear();
            d = new Deck();
            gameOver = false;
            for (int r = 0; r < cards.length; r++) {
                for (int c = 0; c < cards.length; c++) {
                    cards[r][c] = d.getRandomCard();
                }
            }
        }
    }

    public void mouseReleased(MouseEvent e) { }
    public void mouseEntered(MouseEvent e) { }
    public void mouseExited(MouseEvent e) { }
    public void mouseClicked(MouseEvent e) { }
}