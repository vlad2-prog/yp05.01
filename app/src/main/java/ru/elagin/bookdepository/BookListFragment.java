package ru.elagin.bookdepository;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookListFragment extends Fragment {

    private RecyclerView mBookRecyclerView;
    private BookAdapter mAdapter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_book_list, container, false);

        mBookRecyclerView = view.findViewById(R.id.book_recycler_view);
        mBookRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));

        updateUI();

        return view;
    }

    @Override
    public void onCreateOptionsMenu(Menu menu, MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_book_list, menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_item_share_list) {
            shareBookList();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ========== СКРИНШОТ: НАЧАЛО (Метод shareBookList) ==========
    private void shareBookList() {
        List<Book> books = BookLab.get(getActivity()).getBooks();

        if (books == null || books.isEmpty()) {
            Toast.makeText(getActivity(), "Список книг пуст", Toast.LENGTH_SHORT).show();
            return;
        }

        // Формируем текст списка книг
        StringBuilder sb = new StringBuilder();
        sb.append("Мои книги:\n\n");

        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            String status = book.isReaded() ? "✓ Прочитана" : "○ Не прочитана";
            sb.append(i + 1).append(". ").append(book.getTitle()).append(" — ").append(status).append("\n");
        }

        // Создаём неявный интент
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_list_subject));

        // Проверка безопасности
        PackageManager packageManager = getActivity().getPackageManager();
        if (intent.resolveActivity(packageManager) != null) {
            Intent chooserIntent = Intent.createChooser(intent, getString(R.string.share_list_title));
            startActivity(chooserIntent);
        } else {
            Toast.makeText(getActivity(), "Нет приложений для отправки сообщений", Toast.LENGTH_SHORT).show();
        }
    }
    // ========== СКРИНШОТ: КОНЕЦ ==========

    private void updateUI() {
        BookLab bookLab = BookLab.get(getActivity());
        List<Book> books = bookLab.getBooks();

        if (mAdapter == null) {
            mAdapter = new BookAdapter(books);
            mBookRecyclerView.setAdapter(mAdapter);
        } else {
            mAdapter.setBooks(books);
            mAdapter.notifyDataSetChanged();
        }
    }

    // Внутренний класс адаптера
    private class BookAdapter extends RecyclerView.Adapter<BookHolder> {
        private List<Book> mBooks;

        public BookAdapter(List<Book> books) {
            mBooks = books;
        }

        public void setBooks(List<Book> books) {
            mBooks = books;
        }

        @Override
        public BookHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LayoutInflater inflater = LayoutInflater.from(getActivity());
            View view = inflater.inflate(R.layout.list_item_book, parent, false);
            return new BookHolder(view);
        }

        @Override
        public void onBindViewHolder(BookHolder holder, int position) {
            Book book = mBooks.get(position);
            holder.bind(book);
        }

        @Override
        public int getItemCount() {
            return mBooks.size();
        }
    }

    private class BookHolder extends RecyclerView.ViewHolder {
        private TextView mTitleTextView;
        private TextView mDateTextView;
        private Book mBook;

        public BookHolder(View itemView) {
            super(itemView);
            mTitleTextView = itemView.findViewById(R.id.book_title);
            mDateTextView = itemView.findViewById(R.id.book_date);

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = BookPagerActivity.newIntent(getActivity(), mBook.getId());
                    startActivity(intent);
                }
            });
        }

        public void bind(Book book) {
            mBook = book;
            mTitleTextView.setText(mBook.getTitle());
            mDateTextView.setText(android.text.format.DateFormat.format("dd.MM.yyyy", mBook.getDate()));
        }
    }
}