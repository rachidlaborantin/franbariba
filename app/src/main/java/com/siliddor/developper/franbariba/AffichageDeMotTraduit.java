package com.siliddor.developper.franbariba;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.leanback.widget.SeekBar;
import androidx.preference.Preference;

import android.app.Dialog;
import android.app.Notification;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.warkiz.widget.IndicatorSeekBar;
import com.warkiz.widget.OnSeekChangeListener;
import com.warkiz.widget.SeekParams;

public class AffichageDeMotTraduit extends Fragment {
    IndicatorSeekBar seekBar;
    TextView valeur, title, summary;
    SwitchCompat mettreMaj, masquerFab;
    SauvegardePreferences sauvegardePreferences;
    SharedPreferences sharedPreferences;
    AppFirstTime appFirstTime;
    RelativeLayout preference;
    public static AffichageDeMotTraduit newInstance() {
        return new AffichageDeMotTraduit();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_affichage_de_mot_traduit, container, false);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        sauvegardePreferences = new SauvegardePreferences(requireContext());
        appFirstTime = new AppFirstTime(requireContext());
        seekBar = new IndicatorSeekBar(requireContext());
        //seekBar = view.findViewById(R.id.seekbar1);
        valeur = view.findViewById(R.id.valeur);
        mettreMaj = view.findViewById(R.id.boutonMettreMajuscule);
        masquerFab = view.findViewById(R.id.boutonMasquerFab);
        preference = view.findViewById(R.id.preference);

        sharedPreferences = getActivity().getSharedPreferences("com.franbariba.preference", 0);
        switch (appFirstTime.appGetFirstTimeRun()){
            case 0:
                //L'appli a ete installé pour la premiere fois
                sauvegardePreferences.EffacerPreference();
                break;
            case 1:
                //Demarrage normal

                SharedPreferences.OnSharedPreferenceChangeListener sharedPreferenceChangeListener = new SharedPreferences.OnSharedPreferenceChangeListener() {
                    @Override
                    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {

                        seekBar.setOnSeekChangeListener(new OnSeekChangeListener() {
                            @Override
                            public void onSeeking(SeekParams seekParams) {
                                sauvegardePreferences.EnregistrerPreferenceInt("niveauPolice", seekBar.getProgress());
                                valeur.setText(String.valueOf(seekBar.getProgress()));
                            }

                            @Override
                            public void onStartTrackingTouch(IndicatorSeekBar seekBar) {

                            }

                            @Override
                            public void onStopTrackingTouch(IndicatorSeekBar seekBar) {
                                seekBar.setProgress(sauvegardePreferences.RecupererPreferenceInt("niveauPolice"));

                            }
                        });

                        if(sharedPreferences.contains("niveauPolice")){
                            seekBar.setProgress(sauvegardePreferences.RecupererPreferenceInt("niveauPolice"));
                        }else {
                            seekBar.setProgress(35);
                        }
                    }
                };
                sharedPreferences.registerOnSharedPreferenceChangeListener(sharedPreferenceChangeListener);


                assert preference != null;
                preference.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        afficherBoiteDeDialogue();
                    }
                });

                assert getTargetFragment() != null;

                //Reglage pour mettre le texte en majuscule

                mettreMaj.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (mettreMaj.isChecked()){
                            sauvegardePreferences.EnregistrerPreferenceBoolean("majusculeActif", true);
                            sauvegardePreferences.EnregistrerPreferenceString("majusculeOn", "vrai");
                            Toast.makeText(getContext(), "Texte mis en majuscule", Toast.LENGTH_SHORT).show();
                        }else {
                            sauvegardePreferences.EnregistrerPreferenceBoolean("majusculeNonActif", false);
                            sauvegardePreferences.EnregistrerPreferenceString("majusculeOn", "faux");
                            Toast.makeText(requireContext(), "Texte mis en miniscule", Toast.LENGTH_SHORT).show();
                        }
                    }
                });

                //Reglage affichage du bouton de recherche flottant

                masquerFab.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        if (masquerFab.isChecked()){
                            sauvegardePreferences.EnregistrerPreferenceBoolean("boutonActif", true);
                            sauvegardePreferences.EnregistrerPreferenceString("boutonOn", "vrai");
                            Toast.makeText(requireContext(), "Bouton masqué", Toast.LENGTH_SHORT).show();
                        }else {
                            sauvegardePreferences.EnregistrerPreferenceBoolean("boutonNonActif", false);
                            sauvegardePreferences.EnregistrerPreferenceString("boutonOn", "faux");
                            Toast.makeText(requireContext(), "Bouton affiché", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
                break;
            case 2:
                //Il s'agit d'une nouvelle version
                //Affichage de nouveaux parametres ajoutes
        }

        super.onViewCreated(view, savedInstanceState);
    }

    private void afficherBoiteDeDialogue(){
        FragmentManager fragmentManager = getParentFragmentManager();
        AlertDialogCouleur alertDialogCouleur = AlertDialogCouleur.newInstance("Changer les couleurs:");
        alertDialogCouleur.show(fragmentManager, "alert_dialog_couleur");
    }
}
