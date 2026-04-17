package ru.elagin.bookdepository;

import java.util.Date;
import java.util.UUID;

public class Book {
    private UUID mId;
    private String mTitle;
    private Date mDate;
    private boolean mReaded;
    private String mImagePath;  // Путь к изображению обложки

    // НАЧАЛО: Шаг 5 - Добавление конструкторов
    public Book() {
        mId = UUID.randomUUID();
        mDate = new Date();
    }

    public Book(UUID id) {
        mId = id;
        mDate = new Date();
        mTitle = "";
    }
    // КОНЕЦ: Шаг 5 - Добавление конструкторов

    // Геттеры и сеттеры
    public UUID getId() {
        return mId;
    }

    public String getTitle() {
        return mTitle;
    }

    public void setTitle(String title) {
        mTitle = title;
    }

    public Date getDate() {
        return mDate;
    }

    public void setDate(Date date) {
        mDate = date;
    }

    public boolean isReaded() {
        return mReaded;
    }

    public void setReaded(boolean readed) {
        mReaded = readed;
    }

    // ========== СКРИНШОТ: НАЧАЛО ==========
    // Геттер и сеттер для пути к изображению обложки
    public String getImagePath() {
        return mImagePath;
    }

    public void setImagePath(String imagePath) {
        mImagePath = imagePath;
    }
    // ========== СКРИНШОТ: КОНЕЦ ==========

    // ========== СКРИНШОТ 4: НАЧАЛО (добавлен для камеры) ==========
    /**
     * Возвращает имя файла для фотографии обложки книги
     * Формат: IMG_<ID_книги>.jpg
     */
    public String getPhotoFilename() {
        return "IMG_" + getId().toString() + ".jpg";
    }
    // ========== СКРИНШОТ 4: КОНЕЦ (добавлен для камеры) ==========
}