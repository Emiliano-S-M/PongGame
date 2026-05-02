package app;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.util.HashSet;
import java.util.Set;

public class MainApp extends Application {

    final int WIDTH = 800;
    final int HEIGHT = 600;

    double ballX = (double) WIDTH /2;
    double ballY = (double) HEIGHT /2;

    double ballDX = 6;
    double ballDY = 4;
    int ballSize = 10;

    double paddle1Y = (double) HEIGHT / 2 - 50;
    double paddle2Y = (double) HEIGHT / 2 - 50;
    int paddleWidth = 10;
    int paddleHeight = 100;
    double paddleSpeed = 6;

    int score1 = 0;
    int score2 = 0;

    Set<KeyCode> keys = new HashSet<>();

    @Override
    public void start(Stage primaryStage){
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        Scene scene = new Scene(new StackPane(canvas));

        scene.setOnKeyPressed(e -> keys.add(e.getCode()));
        scene.setOnKeyReleased(e -> keys.remove(e.getCode()));

        new AnimationTimer() {
            @Override
            public void handle(long now){
                update();
                render(gc);
            }
        }.start();

        primaryStage.setScene(scene);
        primaryStage.setTitle("Pong CanalDev");
        primaryStage.show();
    }


    void update() {

        // Movimiento de raqueta izquierda
        if (keys.contains(KeyCode.W)) paddle1Y -= paddleSpeed;
        if (keys.contains(KeyCode.S)) paddle1Y += paddleSpeed;
        // Evitar que raqueta izquierda salga de pantalla
        paddle1Y = Math.max(0, Math.min(HEIGHT - paddleHeight, paddle1Y));


        // Movimiento de raqueta derecha
        if (keys.contains(KeyCode.UP)) paddle2Y -= paddleSpeed;
        if (keys.contains(KeyCode.DOWN)) paddle2Y += paddleSpeed;
        paddle2Y = Math.max(0, Math.min(HEIGHT - paddleHeight, paddle2Y));

        // Movimiento de la pelota
        ballX += ballDX;
        ballY += ballDY;

        //Rebote arriba y abajo
        if(ballY <= 0 || ballY >= HEIGHT - ballSize) {
            ballDY *= -1;
        }

        // Colisión de la raqueta derecha
        if(ballDX > 0 &&
        ballX + ballSize >= WIDTH - 20 &&
        ballY + ballSize >= paddle2Y &&
        ballY <= paddle2Y + paddleHeight) {
            ballX  = WIDTH - 20 - ballSize;
            ballDX = -Math.abs(ballDX);
        }

        // Colisión de la raqueta izquierda
        if(ballDX < 0 &&
        ballX <= 10 + paddleWidth &&
        ballY + ballSize >= paddle1Y &&
        ballY <= paddle1Y + paddleHeight) {
            ballX = 20 + paddleWidth;
            ballDX = Math.abs(ballDX);
        }

        // Puntos jugador derecho
        if (ballX <= 0){
            score2++;
            resetBall();
        }

        // Puntos jugador izquierdo
        if (ballX > WIDTH) {
            score1++;
            resetBall();
        }
    }

    void resetBall(){
        ballX = (double) WIDTH / 2;
        ballY = (double) HEIGHT / 2;

        ballDX = (Math.random() > 0.5 ? 4 : -4);
        ballDY = (Math.random() * 4 - 2);
    }

    void render(GraphicsContext gc) {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // Paletas
        gc.setFill(Color.WHITE);
        gc.fillRect(10, paddle1Y, paddleWidth, paddleHeight);
        gc.fillRect(WIDTH - 20, paddle2Y, paddleWidth, paddleHeight);

        // Pelota
        gc.setFill(Color.RED);
        gc.fillOval(ballX, ballY, ballSize, ballSize);

        // Marcador
        gc.setFill(Color.WHITE);
        gc.fillText(score1 + " - " + score2, (double) WIDTH /2 - 20, 30);

    }

    public static void main(String[] args) {
        launch(args);
    }
}
