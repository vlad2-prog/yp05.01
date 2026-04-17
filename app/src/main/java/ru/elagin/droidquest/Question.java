package ru.elagin.droidquest;

public class Question {
    private int mTextResId;      // ID строкового ресурса вопроса
    private boolean mAnswerTrue; // Правильный ответ (true=Да, false=Нет)

    // Конструктор
    public Question(int textResId, boolean answerTrue) {
        mTextResId = textResId;
        mAnswerTrue = answerTrue;
    }

    // Геттеры
    public int getTextResId() {
        return mTextResId;
    }

    public boolean isAnswerTrue() {
        return mAnswerTrue;
    }

    // Сеттеры (опционально)
    public void setTextResId(int textResId) {
        mTextResId = textResId;
    }

    public void setAnswerTrue(boolean answerTrue) {
        mAnswerTrue = answerTrue;
    }
}