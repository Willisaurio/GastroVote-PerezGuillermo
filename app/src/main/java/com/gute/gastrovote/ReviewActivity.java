package com.gute.gastrovote;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.sql.Date;


public class ReviewActivity extends AppCompatActivity {


    private int progress;
    private Bar bar;




    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.review_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        // Set toolbar actionlistener
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> goBack());

        // set callback handler
        // register callback to go back to previous activity
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        Bundle datos = getIntent().getExtras();
        if (datos == null) {
            finish();
            return;
        }
        // catch bar number for later notification
        this.progress = datos.getInt(Utils.PROGRESS_KEY, 0);

        // catch bar for data showing
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            this.bar = datos.getSerializable(Utils.BAR_KEY, Bar.class);
        } else {
            //noinspection deprecation
            this.bar = (Bar) datos.getSerializable(Utils.BAR_KEY);
        }

        // set data to UI
        if (this.bar == null) {
            setResult(RESULT_CANCELED);
            Utils.sayLong(this, "ERROR: NULL BAR");
            finish();
            return;
        }
        TextView tvTapaNameHeader = findViewById(R.id.tvTapaNameHeader),
                tvBarNameHeader = findViewById(R.id.tvBarNameHeader),
                tvResumen = findViewById(R.id.tvResumen);
        tvTapaNameHeader.setText(bar.getTapaName());
        tvBarNameHeader.setText(bar.getBarName());
        if (bar.getReview() != null && !bar.getReview().isEmpty()) {
            tvResumen.setText(bar.getReview());
        } else {
            tvResumen.setText(R.string.no_review);
        }


        // ActionListeners
        findViewById(R.id.clearBtn).setOnClickListener(v -> confirmClearingDialog());
        findViewById(R.id.btnPublish).setOnClickListener(v -> calcular());
        findViewById(R.id.swMeGusta).setOnClickListener(v -> updateLikeTextView());
        findViewById(R.id.cbEstudiante).setOnClickListener(this::checkStudentId);
        // ActionListeners/dynamic UI elements
        ((RatingBar) findViewById(R.id.ratingBar)).setOnRatingBarChangeListener((ratingBar, rating, fromUser) -> updateRatingTv(rating));
        ((SeekBar) findViewById(R.id.seekBar)).setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updateValueForMoneyTv(seekBar, progress, fromUser);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });


        // Notifications channel
        NtfHelper.createNotificationChannel(this);

        // TODO Fix form functions


    } // END ON CREATE

    // Inherited methods from MainActivity (v1)
    private void confirmClearingDialog() {
        // 1. Instantiate an AlertDialog.Builder with its constructor
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this, R.style.custom_alert_dialog);

        // 2. Chain together various setter methods to set the dialog characteristics
        builder.setMessage(getString(R.string.clear_confirm_dialog))
                .setTitle(getString(R.string.clear_confirm_dialog_title));

        // Add the buttons
        builder.setPositiveButton(getString(R.string.clear_lwc), (dialog, id) -> {
            // User clicked the "Delete" button
            clearForm();
        });

        builder.setNegativeButton(getString(R.string.cancel_lwc), (dialog, id) -> {
            // User canceled the dialog
            dialog.dismiss();
        });

        // 3. Get the AlertDialog from create() and show it
        AlertDialog dialog = builder.create();
        dialog.show();
    }
    public void clearForm() {
        RadioButton rb1 = findViewById(R.id.sizeRb1), rb2 = findViewById(R.id.sizeRb2), rb3 = findViewById(R.id.sizeRb3);
        rb1.setChecked(true);
        rb2.setChecked(false);
        rb3.setChecked(false);
        SeekBar sb = findViewById(R.id.seekBar);
        sb.setProgress(5);
        RatingBar rb = findViewById(R.id.ratingBar);
        rb.setRating(0);
        TextView tvRating = findViewById(R.id.tvRating);
        tvRating.setText(R.string.not_rated);
        EditText comment = findViewById(R.id.editTextTextMultiLine);
        comment.setText("");

        CheckBox cbVegan = findViewById(R.id.cbVegan), cbGlutenFree = findViewById(R.id.cbGlutenFree), cbSpicy = findViewById(R.id.cbSpicy);
        cbVegan.setChecked(false);
        cbGlutenFree.setChecked(false);
        cbSpicy.setChecked(false);


        SwitchMaterial swMeGusta = findViewById(R.id.swMeGusta);
        swMeGusta.setChecked(false);

        CheckBox cbEstudiante = findViewById(R.id.cbEstudiante);
        cbEstudiante.setChecked(false);

        Toast.makeText(this, R.string.cleared, Toast.LENGTH_LONG).show();
    }

    public void updateLikeTextView(){

        TextView tv = findViewById(R.id.tvMeGusta);
        SwitchMaterial s = findViewById(R.id.swMeGusta);
        if (s.isChecked()){
            tv.setText(R.string.i_liked);
        } else {
            tv.setText(R.string.did_u_like);

        }
    }

    public void checkStudentId(View v){
        CheckBox c = findViewById(R.id.cbEstudiante);
        if(c.isChecked()){
            Utils.sayLong(this, getString(R.string.student_id));
        }
    }

    public void calcular(){
        RatingBar rb = findViewById(R.id.ratingBar); // calificacion
        if (rb.getRating() == 0) {Utils.sayLong(this, getResources().getString(R.string.not_rated_2));return;} // check if rating is greater than 0
        CheckBox ch = findViewById(R.id.cbEstudiante), cbVegan = findViewById(R.id.cbVegan), cbGlutenFree = findViewById(R.id.cbGlutenFree), cbSpicy = findViewById(R.id.cbSpicy); // checkBox estudiante
        SeekBar sb = findViewById(R.id.seekBar); // calidad-precio
        SwitchMaterial sw = findViewById(R.id.swMeGusta); // me gusta
        RadioGroup rg = findViewById(R.id.sizeRadioGroup); // tamaño
        TextView tvRating = findViewById(R.id.tvRating); // valoracion (txt)


        int  rBtId = rg.getCheckedRadioButtonId();
        String size, bool;
        byte multi;
        boolean stDisc = ch.isChecked(), vegan = cbVegan.isChecked(), glutenFree = cbGlutenFree.isChecked(), spicy = cbSpicy.isChecked();
        if (rBtId == R.id.sizeRb2) {
            size = getResources().getString(R.string.size_half_2);
            multi = 2;
        } else if (rBtId == R.id.sizeRb3) {
            size = getResources().getString(R.string.size_ration);
            multi = 3;
        } else {
            // defaults to 1
            size = getResources().getString(R.string.size_small);
            multi = 1;
        }
        if ( sw.isChecked() ){
            bool = getResources().getString(R.string.yes);
        } else {
            bool = getResources().getString(R.string.no);
        }

        double price;
        try {
            price = this.bar.getPrecio() * multi;
        } catch (NullPointerException e){
            price = 0;
        }

        String textRating;
        if (rb.getRating() % 1 == 0){
            textRating = String.valueOf((int) rb.getRating());
        } else {
            textRating = String.valueOf(rb.getRating());
        }

        /*
         * String result layout
         * ${tapa} - ${barName}\n
         * ${size} - ${rating}/5 (${ratingText})\n
         * [${vegan}, ${glutenFree}, ${spicy}]\n
         * Value for money: ${valueForMoney}/10 - ${like}\n
         * Cost: ${cost} x ${size} = ${finalCost} €\n
         * [Discount: ${discount}]\n]
         * Final cost {}
         * Comment:
         * ${comment}
         */
        String result = bar.getTapaName()+" - "+bar.getBarName()+"\n" +
                getResources().getString(R.string.size)+": "+size+" - "+textRating+"/5 ("+tvRating.getText()+")\n";
        String tags = "";
        if ( vegan ) {
            tags += getString(R.string.vegetarian);
            if ( glutenFree || spicy ) {
                tags += ", ";
            } else {
                tags += "\n";
            }
        }
        if ( glutenFree ) {
            tags += getString(R.string.gluten_free);
            if ( spicy ) {
                tags += ", ";
            } else {
                tags += "\n";
            }
        }
        if ( spicy ) {
            tags += getString(R.string.spicy)+"\n";
        }
        result += tags;
        result += getResources().getString(R.string.value_for_money)+": "+sb.getProgress()+"/10 - "+getResources().getString(R.string.like)+": "+bool+"\n" +
                getResources().getString(R.string.res_price)+bar.getPrecio()+" x "+multi+" = "+price+" €\n";
        if (stDisc) {
            result += getResources().getString(R.string.res_disc)+"-"+((double) Math.round(price*10)/100.0)+" €\n";
            // aplicar descuento
            price = price * 0.9;
            // round to 2 decimals
            price = Math.round(price * 100.0) / 100.0;
        }
        result += getResources().getString(R.string.res_final_price)+price+" €";


        EditText editTextComment = findViewById(R.id.editTextTextMultiLine);
        String comment = editTextComment.getText().toString();
        if (!comment.isBlank()){
            result += "\n"+getResources().getString(R.string.comment)+":\n"+comment;
        }


        if(ch.isChecked()){
            Toast.makeText(this, R.string.calculated, Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, R.string.not_discount, Toast.LENGTH_LONG).show();
        }


        // check if bar was already done
        if (!bar.isDone()){
            this.progress++;
            PreferencesHandler.saveProgress(this, this.progress);
        }

        // completar bar
        bar.setDone(true);
        bar.setReview(result);
        new RepoBar(this).updateBar(bar); // this works

        // create a review and insert it into de DB
        new RepoReview(this).insertReview(new Review(bar.getId(),
                Utils.formatDateSQLtoEU(new Date(System.currentTimeMillis()).toString()),
                size,
                price,
                rb.getRating(),
                (byte) sb.getProgress(),
                tags,
                sw.isChecked(),
                comment));

        goBack(bar);
    }

    private Bar pendingReturnBar;

    // new methods (v2)
    public void goBack(){
        setResult(RESULT_CANCELED);
        finish();
    }
    public void goBack(Bar bar){
        pendingReturnBar = bar;
        checkPermissionAndNotify(bar);
    }
    // Dynamic UI utils (old methods from v1 rewrited)
    public void updateRatingTv(float rating){
        TextView tv = findViewById(R.id.tvRating);
        if (rating >= 5){
            tv.setText(R.string.review_5);
        } else if (rating >= 4){
            tv.setText(R.string.review_4);
        } else if (rating >= 3){
            tv.setText(R.string.review_3);
        } else if (rating >= 2){
            tv.setText(R.string.review_2);
        } else if (rating > 0){
            tv.setText(R.string.review_1);
        } else {
            tv.setText(R.string.not_rated);
        }
    }

    public void updateValueForMoneyTv(SeekBar seekBar, int progress, boolean fromUser){
        ((TextView)findViewById(R.id.tvScore)).setText(getString(R.string.value_for_moeny_score, progress));
    }



    // NOTIFICATIONS LAUNCHING AND HANDLING AND SO ON idk
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    showNotification();
                }
                if (pendingReturnBar != null) {
                    finishWithResult(pendingReturnBar);
                }
            });
    private void checkPermissionAndNotify(Bar bar) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED) {
                showNotification();
                finishWithResult(bar);
            } else {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        } else {
            showNotification();
            finishWithResult(bar);
        }
    }

    private void finishWithResult(Bar bar) {
        Intent infoCarrier = new Intent();
        infoCarrier.putExtra(Utils.PROGRESS_KEY, progress);
        infoCarrier.putExtra(Utils.BAR_KEY, bar);
        setResult(RESULT_OK, infoCarrier);
        finish();
    }

    private void showNotification() {
        Intent intent = new Intent(this, BarInfoActivity.class);
        intent.putExtra(Utils.BAR_KEY, bar);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, NtfHelper.CHANNEL_ID)
                .setSmallIcon(R.drawable.check_ic)
                .setContentTitle(getResources().getString(R.string.progress_ntf_title))
                .setContentText(getResources().getString(R.string.progress_ntf_text, this.progress))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED) {
            NotificationManagerCompat.from(this).notify(NtfHelper.NOTIFICATION_ID, builder.build());
        }
    }
}
