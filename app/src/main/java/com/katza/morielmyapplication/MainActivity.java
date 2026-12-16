package com.katza.morielmyapplication;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity implements
        SeekBar.OnSeekBarChangeListener,
        View.OnClickListener,
        CompoundButton.OnCheckedChangeListener {

    TextView tvUserName;
    Button btnSendMessage;
    Button btnFollow;
    CompoundButton mySwitch;

    ImageView btn_img1, btn_img2;
    SeekBar mySeekBar;

    EditText etMin, etMax;
    TextView tvGuess;
    Button btnMinus10, btnMinus1, btnPlus1, btnPlus10;

    Button btnCheck, btnPlayAgain, btnStart;

    TextView tvResult, tvCount, tvHistory;
    TextView ivTrophy;

    int count = 0;
    int secretNumber;
    int currentGuess = 50;

    int min = 1;
    int max = 100;
    int defaultResultColor;

    static final int MAX_ATTEMPTS = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvUserName = findViewById(R.id.tvUserName);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        btnFollow = findViewById(R.id.btnFollow);

        mySeekBar = findViewById(R.id.mySeekBar);
        btn_img1 = findViewById(R.id.btn_img1);
        btn_img2 = findViewById(R.id.btn_img2);

        mySwitch = findViewById(R.id.switch1);

        etMin = findViewById(R.id.etMin);
        etMax = findViewById(R.id.etMax);
        tvGuess = findViewById(R.id.tvGuess);

        btnMinus10 = findViewById(R.id.btnMinus10);
        btnMinus1 = findViewById(R.id.btnMinus1);
        btnPlus1 = findViewById(R.id.btnPlus1);
        btnPlus10 = findViewById(R.id.btnPlus10);

        btnCheck = findViewById(R.id.btnCheck);
        btnPlayAgain = findViewById(R.id.btnPlayAgain);
        btnStart = findViewById(R.id.btnStart);

        tvResult = findViewById(R.id.tvResult);
        tvCount = findViewById(R.id.tvCount);
        tvHistory = findViewById(R.id.tvHistory);
        ivTrophy = findViewById(R.id.ivTrophy);

        defaultResultColor = tvResult.getCurrentTextColor();

        mySeekBar.setOnSeekBarChangeListener(this);
        btnSendMessage.setOnClickListener(this);
        btnFollow.setOnClickListener(this);
        mySwitch.setOnCheckedChangeListener(this);

        btnStart.setOnClickListener(this);
        btnCheck.setOnClickListener(this);
        btnPlayAgain.setOnClickListener(this);

        btnMinus10.setOnClickListener(this);
        btnMinus1.setOnClickListener(this);
        btnPlus1.setOnClickListener(this);
        btnPlus10.setOnClickListener(this);

        mySwitch.setChecked(false);

        btnSendMessage.setVisibility(View.INVISIBLE);
        btnFollow.setVisibility(View.INVISIBLE);
        ivTrophy.setVisibility(View.INVISIBLE);

        btn_img1.setAlpha(0f);
        btn_img2.setAlpha(1f);

        tvResult.setText("בחר טווח מספרים ולחץ על התחל משחק");
        setGuessControlsEnabled(false);
        setGuessControlsAble(true);


    }

    public void startGameFromRange() {
        String minText = etMin.getText().toString().trim();
        String maxText = etMax.getText().toString().trim();

        if (minText.isEmpty() || maxText.isEmpty()) {
            tvResult.setText("אנא הכנס את שני המספרים");
            tvResult.setTextColor(Color.RED);
            return;
        }

        try {
            min = Integer.parseInt(minText);
            max = Integer.parseInt(maxText);
        } catch (NumberFormatException e) {
            tvResult.setText("אנא הכנס מספרים חוקיים");
            tvResult.setTextColor(Color.RED);
            return;
        }


        startNewGame();
    }


    public void startNewGame() {
        Random random = new Random();
        secretNumber = random.nextInt(max - min + 1) + min;

        count = 0;
        currentGuess = (min + max) / 2;

        tvGuess.setText(String.valueOf(currentGuess));
        tvCount.setText("מספר ניסיונות: 0 / " + MAX_ATTEMPTS);

        tvResult.setText("נחש מספר בין " + min + " ל-" + max);
        tvResult.setTextColor(defaultResultColor);

        tvHistory.setText("הניחושים הקודמים:\n");

        ivTrophy.setVisibility(View.INVISIBLE);
        setGuessControlsEnabled(true);
        setGuessControlsAble(false);



    }

    private void changeGuess(int delta) {
        currentGuess += delta;

        if (currentGuess > max) {
            currentGuess = max;
        } else if (currentGuess < min) {
            currentGuess = min;
        }

        tvGuess.setText(String.valueOf(currentGuess));
    }
    private void setGuessControlsAble(boolean able) {
        etMax.setEnabled(able);
        etMin.setEnabled(able);

    }

    private void setGuessControlsEnabled(boolean enabled) {
        btnMinus10.setEnabled(enabled);
        btnMinus1.setEnabled(enabled);
        btnPlus1.setEnabled(enabled);
        btnPlus10.setEnabled(enabled);
        btnCheck.setEnabled(enabled);
        etMax.setEnabled(enabled);
        etMin.setEnabled(enabled);
    }

    public void checkGuess() {
        count++;
        tvCount.setText("מספר ניסיונות: " + count + " / " + MAX_ATTEMPTS);

        if (count == 1) {
            tvHistory.setText("הניחושים הקודמים: " + currentGuess);
        } else {
            tvHistory.append(", " + currentGuess);
        }



        int distance = Math.abs(secretNumber - currentGuess);

        // 1. ניצחון (תקף גם בניסיון העשירי)
        if (distance == 0) {
            tvResult.setText("🏆 כל הכבוד! הצלחת לגלות ב-" + count + " צעדים!");
            tvResult.setTextColor(Color.parseColor("#2E7D32"));
            ivTrophy.setVisibility(View.VISIBLE);
            setGuessControlsEnabled(false);
            return;
        }

        // 2. הפסד - נגמרו 10 הניסיונות
        if (count >= MAX_ATTEMPTS) {
            tvResult.setText("הפסדת! המספר שהוגרל הוא: " + secretNumber);
            tvResult.setTextColor(Color.RED);
            setGuessControlsEnabled(false);
            setGuessControlsAble(true);

            return;
        }

        // 3. ניחוש שגוי - כיוון + חם/קר בצבע אדום
        String direction = (currentGuess > secretNumber) ? "המספר גדול מדי!" : "המספר קטן מדי!";
        String temperature = getTemperatureHint(distance);

        tvResult.setText(direction + " " + temperature);
        tvResult.setTextColor(Color.RED);
    }

    private String getTemperatureHint(int distance) {
        if (distance <= 5) {
            return "🔥 רותח";
        } else if (distance <= 10) {
            return "☀️ חם";
        } else if (distance <= 20) {
            return "💧 קר";
        } else {
            return "❄️ קפוא";
        }
    }

    @Override
    public void onClick(View view) {
        int id = view.getId();

        if (id == R.id.btnSendMessage) {
            Toast.makeText(this, R.string.opening_chat, Toast.LENGTH_SHORT).show();
        } else if (id == R.id.btnFollow) {
            Toast.makeText(this, R.string.started_following, Toast.LENGTH_SHORT).show();
            btnFollow.setText(R.string.following);
        } else if (id == R.id.btnStart) {
            startGameFromRange();
        } else if (id == R.id.btnPlayAgain) {
            startGameFromRange();
        } else if (id == R.id.btnCheck) {
            checkGuess();
        } else if (id == R.id.btnMinus10) {
            changeGuess(-10);
        } else if (id == R.id.btnMinus1) {
            changeGuess(-1);
        } else if (id == R.id.btnPlus1) {
            changeGuess(1);
        } else if (id == R.id.btnPlus10) {
            changeGuess(10);
        }
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int i, boolean b) {
        float alpha = i / 100.0f;
        float alpha2 = 1.0f - alpha;

        btn_img1.setAlpha(alpha);
        btn_img2.setAlpha(alpha2);
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
    }

    @Override
    public void onCheckedChanged(@NonNull CompoundButton compoundButton, boolean b) {
        if (b) {
            btnSendMessage.setVisibility(View.VISIBLE);
            btnFollow.setVisibility(View.VISIBLE);
            Toast.makeText(this, "true", Toast.LENGTH_SHORT).show();
        } else {
            btnSendMessage.setVisibility(View.INVISIBLE);
            btnFollow.setVisibility(View.INVISIBLE);
            Toast.makeText(this, "false", Toast.LENGTH_SHORT).show();
        }
    }
}