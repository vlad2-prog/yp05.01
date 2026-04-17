package ru.elagin.bookdepository;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.UUID;

public class BookFragment extends Fragment {
    private static final String TAG = "BookFragment";

    private static final String ARG_BOOK_ID = "book_id";

    private Book mBook;
    private EditText mTitleField;
    private CheckBox mReadedCheckBox;

    public static BookFragment newInstance(UUID bookId) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_BOOK_ID, bookId);
        BookFragment fragment = new BookFragment();
        fragment.setArguments(args);
        return fragment;
    }

    // ========== НАЧАЛО СКРИНШОТА (onCreate с setHasOptionsMenu) ==========
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);  // Включаем меню для фрагмента
        Log.d(TAG, "onCreate() вызван");

        // Получаем ID книги из аргументов
        UUID bookId = (UUID) getArguments().getSerializable(ARG_BOOK_ID);
        mBook = BookLab.get(getActivity()).getBook(bookId);
    }
    // ========== КОНЕЦ СКРИНШОТА ==========


    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_book, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_item_delete_book) {
            // Удаляем книгу из BookLab
            BookLab.get(getActivity()).deleteBook(mBook);
            // Закрываем активность и возвращаемся к списку
            getActivity().finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    // ========== КОНЕЦ СКРИНШОТА ==========

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView() вызван");
        View view = inflater.inflate(R.layout.fragment_book, container, false);

        // Поле для ввода названия книги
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

        // Отображение даты добавления книги
        TextView dateTextView = view.findViewById(R.id.book_date);
        if (dateTextView != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            dateTextView.setText(sdf.format(mBook.getDate()));
        }

        // CheckBox для отметки "Прочитана"
        mReadedCheckBox = view.findViewById(R.id.book_reader);
        mReadedCheckBox.setChecked(mBook.isReaded());
        mReadedCheckBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                mBook.setReaded(isChecked);
                Log.d(TAG, "Книга прочитана: " + isChecked);
            }
        });

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() вызван");
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() вызван");
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() вызван");
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() вызван");
        if (mBook.getTitle() != null && !mBook.getTitle().isEmpty()) {
            Log.d(TAG, "Сохраненное название: " + mBook.getTitle());
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        Log.d(TAG, "onDestroyView() вызван");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() вызван");
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach() вызван");
    }
}