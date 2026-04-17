package ru.elagin.droidquest;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "QuestActivity";
    private static final String KEY_INDEX = "index";


    private static final String KEY_IS_DECEIVER = "is_deceiver"; // НОВАЯ КОНСТАНТА для сохранения флага


    private static final int REQUEST_CODE_DECEIT = 0;

    private Button mTrueButton;
    private Button mFalseButton;
    private Button mDeceitButton;
    private ImageButton mNextButton;
    private ImageButton mPrevButton;
    private TextView mQuestionTextView;

    private boolean mIsDeceiver; // Флаг, подсмотрел ли пользователь ответ

    private Question[] mQuestionBank;
    private int mCurrentIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mQuestionBank = new Question[]{
                new Question(R.string.question_text, true),
                new Question(R.string.question_2, false),
                new Question(R.string.question_3, true),
                new Question(R.string.question_4, true),
                new Question(R.string.question_5, false),
                new Question(R.string.question_6, false),
                new Question(R.string.question_7, true),
                new Question(R.string.question_8, true),
                new Question(R.string.question_9, true),
                new Question(R.string.question_10, false)
        };

        mTrueButton = findViewById(R.id.true_button);
        mFalseButton = findViewById(R.id.false_button);
        mDeceitButton = findViewById(R.id.deceit_button);
        mNextButton = findViewById(R.id.next_button);
        mPrevButton = findViewById(R.id.prev_button);
        mQuestionTextView = findViewById(R.id.question_text_view);
        // Восстановление сохранённого состояния (индекс и флаг обмана)
        if (savedInstanceState != null) {
            mCurrentIndex = savedInstanceState.getInt(KEY_INDEX, 0);
            mIsDeceiver = savedInstanceState.getBoolean(KEY_IS_DECEIVER, false); // ВОССТАНАВЛИВАЕМ ФЛАГ
            Log.d(TAG, "Восстановлен индекс: " + mCurrentIndex + ", флаг обмана: " + mIsDeceiver);
        }
        
        mTrueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(true);
            }
        });

        mFalseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkAnswer(false);
            }
        });

        // Обработчик кнопки "Далее" (со сбросом флага)
        mNextButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                mIsDeceiver = false;
                updateQuestion();
            }
        });

        // Обработчик кнопки "Назад" (со сбросом флага)
        mPrevButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex - 1 + mQuestionBank.length) % mQuestionBank.length;
                mIsDeceiver = false;
                updateQuestion();
            }
        });

        // Обработчик кнопки "Обмануть!"
        mDeceitButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
                Intent intent = DeceitActivity.newIntent(MainActivity.this, answerIsTrue);
                startActivityForResult(intent, REQUEST_CODE_DECEIT);
            }
        });

        // Обработчик нажатия на текст вопроса
        mQuestionTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mCurrentIndex = (mCurrentIndex + 1) % mQuestionBank.length;
                updateQuestion();
            }
        });

        updateQuestion();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) {
            return;
        }

        if (requestCode == REQUEST_CODE_DECEIT) {
            if (data != null) {
                mIsDeceiver = DeceitActivity.wasAnswerShown(data);
                Log.d(TAG, "Получен флаг обмана: " + mIsDeceiver);
            }
        }
    }

    // ========== СКРИНШОТ 14 (строки 130-140) ==========
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_INDEX, mCurrentIndex);
        outState.putBoolean(KEY_IS_DECEIVER, mIsDeceiver); // СОХРАНЯЕМ ФЛАГ
        Log.d(TAG, "Сохранён индекс: " + mCurrentIndex + ", флаг обмана: " + mIsDeceiver);
    }
    // ========== КОНЕЦ СКРИНШОТА 14 ==========

    private void updateQuestion() {
        int questionText = mQuestionBank[mCurrentIndex].getTextResId();
        mQuestionTextView.setText(questionText);
    }

    private void checkAnswer(boolean userPressedTrue) {
        boolean answerIsTrue = mQuestionBank[mCurrentIndex].isAnswerTrue();
        int messageResId;

        if (mIsDeceiver) {
            messageResId = R.string.judgment_toast;
        } else {
            if (userPressedTrue == answerIsTrue) {
                messageResId = R.string.correct_toast;
            } else {
                messageResId = R.string.incorrect_toast;
            }
        }

        Toast.makeText(this, messageResId, Toast.LENGTH_SHORT).show();
    }
}