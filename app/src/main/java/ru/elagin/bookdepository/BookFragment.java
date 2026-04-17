package ru.elagin.bookdepository;

import android.Manifest;
import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class BookFragment extends Fragment {

    private static final String TAG = "BookFragment";
    private static final String ARG_BOOK_ID = "book_id";
    private static final int REQUEST_PHOTO = 1;
    private static final int REQUEST_GALLERY = 2;
    private static final int REQUEST_CAMERA_PERMISSION = 3;

    private Book mBook;
    private File mPhotoFile;
    private ImageButton mPhotoButton;
    private ImageView mPhotoView;
    private EditText mTitleField;
    private CheckBox mReadedCheckBox;
    private Button mReportButton;
    private Button mDateButton;
    private Button mCoverButton;

    public static BookFragment newInstance(UUID bookId) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_BOOK_ID, bookId);
        BookFragment fragment = new BookFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() вызван");

        UUID bookId = (UUID) getArguments().getSerializable(ARG_BOOK_ID);
        mBook = BookLab.get(getActivity()).getBook(bookId);
        mPhotoFile = BookLab.get(getActivity()).getPhotoFile(mBook);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView() вызван");
        View view = inflater.inflate(R.layout.fragment_book, container, false);

        // Поле названия книги
        mTitleField = view.findViewById(R.id.book_title);
        mTitleField.setText(mBook.getTitle());

        mTitleField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mBook.setTitle(s.toString());
                Log.d(TAG, "Название книги: " + mBook.getTitle());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Кнопка выбора даты
        mDateButton = view.findViewById(R.id.book_date);
        updateDateButtonText();
        mDateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePickerDialog();
            }
        });

        // Чекбокс статуса прочтения
        mReadedCheckBox = view.findViewById(R.id.book_reader);
        mReadedCheckBox.setChecked(mBook.isReaded());
        mReadedCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                mBook.setReaded(isChecked);
                Log.d(TAG, "Книга прочитана: " + isChecked);
            }
        });

        // Кнопка камеры и ImageView для фото
        mPhotoButton = view.findViewById(R.id.book_camera);
        mPhotoView = view.findViewById(R.id.book_photo);
        setupCameraButton();

        // ========== СКРИНШОТ 3: НАЧАЛО (обработчик нажатия на фото) ==========
        // Открытие увеличенного изображения при нажатии на миниатюру
        mPhotoView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mPhotoFile != null && mPhotoFile.exists()) {
                    PhotoDialogFragment dialog = PhotoDialogFragment.newInstance(mPhotoFile.getAbsolutePath());
                    dialog.show(getChildFragmentManager(), "PhotoDialog");
                } else {
                    Toast.makeText(getActivity(), "Нет фотографии для просмотра", Toast.LENGTH_SHORT).show();
                }
            }
        });
        // ========== СКРИНШОТ 3: КОНЕЦ (обработчик нажатия на фото) ==========

        // Отображаем фото, если есть
        updatePhotoView();

        // Кнопка отправки отчёта
        mReportButton = view.findViewById(R.id.book_report);
        mReportButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendReportWithImage();
            }
        });

        // Кнопка выбора обложки из галереи
        mCoverButton = view.findViewById(R.id.book_cover_button);
        if (mCoverButton != null) {
            mCoverButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openGallery();
                }
            });
        }

        return view;
    }

    // ========== ДИАЛОГ ВЫБОРА ДАТЫ ==========
    private void showDatePickerDialog() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(mBook.getDate());

        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                getActivity(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        Calendar newDate = Calendar.getInstance();
                        newDate.set(year, month, dayOfMonth);
                        mBook.setDate(newDate.getTime());
                        updateDateButtonText();
                        Log.d(TAG, "Дата изменена: " + mBook.getDate());
                    }
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private void updateDateButtonText() {
        if (mDateButton != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            mDateButton.setText(sdf.format(mBook.getDate()));
        }
    }

    // ========== НАСТРОЙКА КАМЕРЫ ==========
    private void setupCameraButton() {
        final Intent captureImage = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        PackageManager packageManager = getActivity().getPackageManager();
        boolean canTakePhoto = mPhotoFile != null &&
                captureImage.resolveActivity(packageManager) != null;

        if (canTakePhoto) {
            Uri uri;
            if (Build.VERSION.SDK_INT < 24) {
                uri = Uri.fromFile(mPhotoFile);
            } else {
                uri = FileProvider.getUriForFile(getActivity(),
                        "ru.elagin.bookdepository.fileprovider",
                        mPhotoFile);
            }
            captureImage.putExtra(MediaStore.EXTRA_OUTPUT, uri);

            mPhotoButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (ActivityCompat.checkSelfPermission(getActivity(),
                                Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                            requestPermissions(new String[]{Manifest.permission.CAMERA},
                                    REQUEST_CAMERA_PERMISSION);
                        } else {
                            startActivityForResult(captureImage, REQUEST_PHOTO);
                        }
                    } else {
                        startActivityForResult(captureImage, REQUEST_PHOTO);
                    }
                }
            });
        } else {
            mPhotoButton.setEnabled(false);
            Toast.makeText(getActivity(), "Камера недоступна", Toast.LENGTH_SHORT).show();
        }
    }

    // ========== ВЫБОР ОБЛОЖКИ ИЗ ГАЛЕРЕИ ==========
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_GALLERY);
    }

    private void saveImageToInternalStorage(Uri imageUri) {
        try {
            InputStream inputStream = getActivity().getContentResolver().openInputStream(imageUri);
            String fileName = "book_cover_" + System.currentTimeMillis() + ".jpg";
            File file = new File(getActivity().getFilesDir(), fileName);
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();

            mBook.setImagePath(file.getAbsolutePath());
            BookLab.get(getActivity()).updateBook(mBook);

            Toast.makeText(getActivity(), "Обложка сохранена", Toast.LENGTH_SHORT).show();
            updatePhotoView();
        } catch (Exception e) {
            Log.e(TAG, "Ошибка сохранения изображения", e);
            Toast.makeText(getActivity(), "Ошибка сохранения обложки", Toast.LENGTH_SHORT).show();
        }
    }

    // ========== ОТОБРАЖЕНИЕ ФОТО ==========
    private void updatePhotoView() {
        if (mPhotoFile == null || !mPhotoFile.exists()) {
            mPhotoView.setImageDrawable(null);
        } else {
            Bitmap bitmap = PictureUtils.getScaledBitmap(mPhotoFile.getPath(), getActivity());
            mPhotoView.setImageBitmap(bitmap);
        }
    }

    // ========== РАЗРЕШЕНИЯ ==========
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                mPhotoButton.performClick();
            } else {
                Toast.makeText(getActivity(),
                        "Для добавления фото требуется разрешение на камеру",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ========== РЕЗУЛЬТАТЫ ОТ ДРУГИХ АКТИВНОСТЕЙ ==========
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != getActivity().RESULT_OK) {
            return;
        }

        if (requestCode == REQUEST_PHOTO) {
            updatePhotoView();
        } else if (requestCode == REQUEST_GALLERY && data != null) {
            Uri selectedImageUri = data.getData();
            if (selectedImageUri != null) {
                saveImageToInternalStorage(selectedImageUri);
            }
        }
    }

    // ========== ОТПРАВКА ОТЧЁТА ==========
    private String getBookReport() {
        String readedString;
        if (mBook.isReaded()) {
            readedString = getString(R.string.book_report_readed);
        } else {
            readedString = getString(R.string.book_report_unreaded);
        }

        String dateString = android.text.format.DateFormat.getDateFormat(getActivity()).format(mBook.getDate());

        return getString(R.string.book_report,
                mBook.getTitle(),
                dateString,
                readedString);
    }

    private void sendReportWithImage() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_TEXT, getBookReport());
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.book_report_subject));

        if (mBook.getImagePath() != null) {
            File imageFile = new File(mBook.getImagePath());
            if (imageFile.exists()) {
                Uri imageUri = FileProvider.getUriForFile(getActivity(),
                        "ru.elagin.bookdepository.fileprovider",
                        imageFile);
                intent.putExtra(Intent.EXTRA_STREAM, imageUri);
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
        }

        PackageManager packageManager = getActivity().getPackageManager();
        if (intent.resolveActivity(packageManager) != null) {
            Intent chooserIntent = Intent.createChooser(intent, getString(R.string.send_report));
            startActivity(chooserIntent);
        } else {
            Toast.makeText(getActivity(), "Нет приложений для отправки изображений", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() вызван");
        BookLab.get(getActivity()).updateBook(mBook);
    }
}