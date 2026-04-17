package ru.elagin.bookdepository;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import androidx.fragment.app.DialogFragment;
import java.io.File;
public class PhotoDialogFragment extends DialogFragment {
    private static final String ARG_PHOTO_PATH = "photo_path";
    public static PhotoDialogFragment newInstance(String photoPath) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_PATH, photoPath);
        PhotoDialogFragment fragment = new PhotoDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        String photoPath = getArguments().getString(ARG_PHOTO_PATH);
        LayoutInflater inflater = LayoutInflater.from(getActivity());
        View view = inflater.inflate(R.layout.dialog_photo, null);
        ImageView photoView = view.findViewById(R.id.dialog_photo_view);
        if (photoPath != null) {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                // Масштабируем изображение под размер экрана
                Bitmap bitmap = PictureUtils.getScaledBitmap(photoPath, getActivity());
                photoView.setImageBitmap(bitmap);
            }
        }
        return new AlertDialog.Builder(getActivity())
                .setView(view)
                .setTitle("Обложка книги")
                .setPositiveButton("Закрыть", null)
                .create();
    }
}
