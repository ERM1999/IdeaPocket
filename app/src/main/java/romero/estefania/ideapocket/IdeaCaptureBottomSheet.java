package romero.estefania.ideapocket;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class IdeaCaptureBottomSheet extends BottomSheetDialogFragment {

    private IdeaCaptureListener listener;
    private EditText etIdeaText;
    private CardView btnTagWork, btnTagHobby, btnTagPersonal;
    private String selectedTag = "";

    // Colores seleccionados para las etiquetas
    private int colorWorkSelected, colorHobbySelected, colorPersonalSelected;
    private int colorWorkNormal, colorHobbyNormal, colorPersonalNormal;

    public interface IdeaCaptureListener {
        void onIdeaCaptured(String ideaText, String tag);
    }

    public void setIdeaCaptureListener(IdeaCaptureListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        BottomSheetDialog dialog = (BottomSheetDialog) super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        // Configurar para que se expanda completamente
        dialog.setOnShowListener(dialogInterface -> {
            BottomSheetDialog bottomSheetDialog = (BottomSheetDialog) dialogInterface;
            View bottomSheet = bottomSheetDialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                behavior.setSkipCollapsed(true);
                behavior.setHideable(true);
                behavior.setPeekHeight(0);
            }
        });

        return dialog;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null) {
            View bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bottomSheet != null) {
                BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_new_idea, container, false);

        // Obtener colores de recursos
        colorWorkSelected = getResources().getColor(R.color.accent_orange);
        colorHobbySelected = getResources().getColor(R.color.accent_orange);
        colorPersonalSelected = getResources().getColor(R.color.accent_orange);

        colorWorkNormal = getResources().getColor(R.color.tag_work_bg);
        colorHobbyNormal = getResources().getColor(R.color.tag_hobby_bg);
        colorPersonalNormal = getResources().getColor(R.color.tag_personal_bg);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etIdeaText = view.findViewById(R.id.etIdeaText);
        btnTagWork = view.findViewById(R.id.btnTagWork);
        btnTagHobby = view.findViewById(R.id.btnTagHobby);
        btnTagPersonal = view.findViewById(R.id.btnTagPersonal);
        CardView btnSave = view.findViewById(R.id.btnSave);
        View btnClose = view.findViewById(R.id.btnClose);
        CardView btnVoice = view.findViewById(R.id.btnVoice);
        CardView btnPhoto = view.findViewById(R.id.btnPhoto);

        // Botón Cerrar
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        // Botón Guardar
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String ideaText = etIdeaText.getText().toString().trim();
                if (!ideaText.isEmpty()) {
                    if (listener != null) {
                        listener.onIdeaCaptured(ideaText, selectedTag);
                    }
                    dismiss();
                } else {
                    Toast.makeText(getContext(), "Escribe una idea primero", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Configurar botones de voz y foto (próximamente)
        if (btnVoice != null) {
            btnVoice.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(getContext(), "Reconocimiento de voz - Próximamente", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnPhoto != null) {
            btnPhoto.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(getContext(), "Captura por cámara - Próximamente", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Configurar etiquetas
        setupTagButtons();
    }

    private void setupTagButtons() {
        View.OnClickListener tagClickListener = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Resetear todos los colores
                btnTagWork.setCardBackgroundColor(colorWorkNormal);
                btnTagHobby.setCardBackgroundColor(colorHobbyNormal);
                btnTagPersonal.setCardBackgroundColor(colorPersonalNormal);

                // Resetear elevación
                btnTagWork.setElevation(2f);
                btnTagHobby.setElevation(2f);
                btnTagPersonal.setElevation(2f);

                // Seleccionar el clickeado
                if (v == btnTagWork) {
                    btnTagWork.setCardBackgroundColor(colorWorkSelected);
                    btnTagWork.setElevation(6f);
                    selectedTag = "Trabajo";
                } else if (v == btnTagHobby) {
                    btnTagHobby.setCardBackgroundColor(colorHobbySelected);
                    btnTagHobby.setElevation(6f);
                    selectedTag = "Hobby";
                } else if (v == btnTagPersonal) {
                    btnTagPersonal.setCardBackgroundColor(colorPersonalSelected);
                    btnTagPersonal.setElevation(6f);
                    selectedTag = "Personal";
                }
            }
        };

        btnTagWork.setOnClickListener(tagClickListener);
        btnTagHobby.setOnClickListener(tagClickListener);
        btnTagPersonal.setOnClickListener(tagClickListener);
    }
}