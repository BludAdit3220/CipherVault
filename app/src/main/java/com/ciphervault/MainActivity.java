package com.ciphervault;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.OpenableColumns;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.material.textfield.TextInputEditText;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_PICK_FILE = 1001;
    private static final int REQUEST_PERMISSIONS = 1002;
    private static final int MODE_ENCRYPT = 0;
    private static final int MODE_DECRYPT = 1;

    private int currentMode = MODE_ENCRYPT;
    private Uri selectedFileUri = null;
    private String selectedFileName = null;

    // UI Components
    private TextView tvSelectedFile;
    private TextInputEditText etPassword;
    private Button btnSelectFile, btnExecute, btnEncrypt, btnDecrypt;
    private ProgressBar progressBar;
    private TextView tvStatus;
    private LinearLayout statusCard;
    private ImageView ivShield;
    private View scanLine;
    private TextView tvModeLabel;
    private LinearLayout llHexStream;

    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private Handler mainHandler = new Handler(Looper.getMainLooper());

    private CryptoEngine cryptoEngine;
    private AnimationManager animationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        cryptoEngine = new CryptoEngine();
        animationManager = new AnimationManager();

        initViews();
        setupClickListeners();
        requestPermissions();
        startAmbientAnimations();
    }

    private void initViews() {
        tvSelectedFile = findViewById(R.id.tv_selected_file);
        etPassword = findViewById(R.id.et_password);
        btnSelectFile = findViewById(R.id.btn_select_file);
        btnExecute = findViewById(R.id.btn_execute);
        btnEncrypt = findViewById(R.id.btn_mode_encrypt);
        btnDecrypt = findViewById(R.id.btn_mode_decrypt);
        progressBar = findViewById(R.id.progress_bar);
        tvStatus = findViewById(R.id.tv_status);
        statusCard = findViewById(R.id.status_card);
        ivShield = findViewById(R.id.iv_shield);
        scanLine = findViewById(R.id.scan_line);
        tvModeLabel = findViewById(R.id.tv_mode_label);
        llHexStream = findViewById(R.id.ll_hex_stream);
    }

    private void setupClickListeners() {
        btnSelectFile.setOnClickListener(v -> {
            animationManager.pulseButton(v);
            openFilePicker();
        });

        btnExecute.setOnClickListener(v -> {
            animationManager.pulseButton(v);
            executeOperation();
        });

        btnEncrypt.setOnClickListener(v -> {
            setMode(MODE_ENCRYPT);
            animationManager.pulseButton(v);
        });

        btnDecrypt.setOnClickListener(v -> {
            setMode(MODE_DECRYPT);
            animationManager.pulseButton(v);
        });
    }

    private void setMode(int mode) {
        currentMode = mode;
        if (mode == MODE_ENCRYPT) {
            btnEncrypt.setBackgroundResource(R.drawable.bg_mode_btn_selected);
            btnEncrypt.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            btnDecrypt.setBackgroundResource(R.drawable.bg_mode_btn);
            btnDecrypt.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            tvModeLabel.setText("ENCRYPT MODE");
            btnExecute.setText("🔒  ENCRYPT FILE");
            updateStatusMessage("Ready to encrypt. Select a file and enter password.", StatusType.IDLE);
        } else {
            btnEncrypt.setBackgroundResource(R.drawable.bg_mode_btn);
            btnEncrypt.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            btnDecrypt.setBackgroundResource(R.drawable.bg_mode_btn_selected);
            btnDecrypt.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            tvModeLabel.setText("DECRYPT MODE");
            btnExecute.setText("🔓  DECRYPT FILE");
            updateStatusMessage("Ready to decrypt. Select an encrypted file and enter password.", StatusType.IDLE);
        }
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select File"), REQUEST_PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_FILE && resultCode == Activity.RESULT_OK && data != null) {
            selectedFileUri = data.getData();
            selectedFileName = getFileName(selectedFileUri);
            tvSelectedFile.setText(selectedFileName != null ? selectedFileName : "file_selected");
            tvSelectedFile.setVisibility(View.VISIBLE);
            animationManager.fadeIn(tvSelectedFile);
            updateStatusMessage("File loaded: " + selectedFileName, StatusType.INFO);
        }
    }

    private String getFileName(Uri uri) {
        if (uri == null) return null;
        String result = null;
        if ("content".equals(uri.getScheme())) {
            try (android.database.Cursor cursor = getContentResolver().query(
                    uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (idx >= 0) result = cursor.getString(idx);
                }
            }
        }
        if (result == null) {
            result = uri.getPath();
            int cut = result != null ? result.lastIndexOf('/') : -1;
            if (cut != -1) result = result.substring(cut + 1);
        }
        return result;
    }

    private void executeOperation() {
        if (selectedFileUri == null) {
            showError("No file selected. Please select a file first.");
            animationManager.shakeView(btnSelectFile);
            return;
        }

        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        if (password.isEmpty()) {
            showError("Password is required. Enter a secure password.");
            animationManager.shakeView(etPassword);
            return;
        }

        if (password.length() < 6) {
            showError("Password too short. Minimum 6 characters required.");
            animationManager.shakeView(etPassword);
            return;
        }

        setUIProcessing(true);
        animationManager.startScanAnimation(scanLine);

        if (currentMode == MODE_ENCRYPT) {
            performEncryption(password);
        } else {
            performDecryption(password);
        }
    }

    private void performEncryption(String password) {
        updateStatusMessage("Initializing AES-256 encryption...", StatusType.PROCESSING);

        executor.execute(() -> {
            try {
                simulateProgress(10, 30, "Generating cryptographic key...");
                byte[] fileData = readFileBytes(selectedFileUri);
                if (fileData == null) throw new Exception("Failed to read file");

                simulateProgress(30, 60, "Encrypting with AES-256-GCM...");
                byte[] encrypted = cryptoEngine.encrypt(fileData, password);

                simulateProgress(60, 85, "Writing encrypted output...");
                String outName = selectedFileName + ".vault";
                Uri outputUri = FileUtils.writeToDownloads(this, encrypted, outName);

                simulateProgress(85, 100, "Finalizing...");

                mainHandler.post(() -> {
                    setUIProcessing(false);
                    animationManager.stopScanAnimation(scanLine);
                    if (outputUri != null) {
                        showSuccess("File encrypted successfully!\nSaved as: " + outName);
                        animationManager.celebrateShield(ivShield);
                    } else {
                        showError("Encryption failed: could not save output file.");
                    }
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    setUIProcessing(false);
                    animationManager.stopScanAnimation(scanLine);
                    showError("Encryption error: " + e.getMessage());
                });
            }
        });
    }

    private void performDecryption(String password) {
        updateStatusMessage("Verifying file integrity...", StatusType.PROCESSING);

        executor.execute(() -> {
            try {
                simulateProgress(10, 30, "Reading encrypted file...");
                byte[] fileData = readFileBytes(selectedFileUri);
                if (fileData == null) throw new Exception("Failed to read file");

                simulateProgress(30, 60, "Decrypting with AES-256-GCM...");
                byte[] decrypted = cryptoEngine.decrypt(fileData, password);

                simulateProgress(60, 85, "Reconstructing original file...");
                String outName = selectedFileName != null && selectedFileName.endsWith(".vault")
                        ? selectedFileName.substring(0, selectedFileName.length() - 6)
                        : "decrypted_" + selectedFileName;
                Uri outputUri = FileUtils.writeToDownloads(this, decrypted, outName);

                simulateProgress(85, 100, "Finalizing...");

                mainHandler.post(() -> {
                    setUIProcessing(false);
                    animationManager.stopScanAnimation(scanLine);
                    if (outputUri != null) {
                        showSuccess("File decrypted successfully!\nSaved as: " + outName);
                        animationManager.celebrateShield(ivShield);
                    } else {
                        showError("Decryption failed: could not save output file.");
                    }
                });

            } catch (javax.crypto.BadPaddingException e) {
                mainHandler.post(() -> {
                    setUIProcessing(false);
                    animationManager.stopScanAnimation(scanLine);
                    showError("Decryption failed: Wrong password or corrupted file.");
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    setUIProcessing(false);
                    animationManager.stopScanAnimation(scanLine);
                    showError("Decryption error: " + (e.getMessage() != null ? e.getMessage() : "Unknown error"));
                });
            }
        });
    }

    private void simulateProgress(int from, int to, String message) throws InterruptedException {
        int steps = to - from;
        for (int i = 0; i <= steps; i++) {
            final int progress = from + i;
            final String msg = (i == 0 || i == steps) ? message : null;
            mainHandler.post(() -> {
                progressBar.setProgress(progress);
                if (msg != null) updateStatusMessage(msg, StatusType.PROCESSING);
            });
            Thread.sleep(20);
        }
    }

    private byte[] readFileBytes(Uri uri) {
        try {
            java.io.InputStream is = getContentResolver().openInputStream(uri);
            if (is == null) return null;
            byte[] data = is.readAllBytes();
            is.close();
            return data;
        } catch (Exception e) {
            return null;
        }
    }

    private void setUIProcessing(boolean processing) {
        btnExecute.setEnabled(!processing);
        btnSelectFile.setEnabled(!processing);
        btnEncrypt.setEnabled(!processing);
        btnDecrypt.setEnabled(!processing);
        progressBar.setVisibility(processing ? View.VISIBLE : View.GONE);
        if (!processing) progressBar.setProgress(0);
    }

    private void updateStatusMessage(String message, StatusType type) {
        mainHandler.post(() -> {
            tvStatus.setText(message);
            switch (type) {
                case SUCCESS:
                    statusCard.setBackgroundResource(R.drawable.bg_status_success);
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.neon_green));
                    break;
                case ERROR:
                    statusCard.setBackgroundResource(R.drawable.bg_status_error);
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.neon_red));
                    break;
                case PROCESSING:
                    statusCard.setBackgroundResource(R.drawable.bg_status_processing);
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.neon_cyan));
                    break;
                default:
                    statusCard.setBackgroundResource(R.drawable.bg_status_idle);
                    tvStatus.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }
            animationManager.fadeIn(statusCard);
        });
    }

    private void showSuccess(String message) {
        updateStatusMessage(message, StatusType.SUCCESS);
        Toast.makeText(this, "✓ " + message.split("\n")[0], Toast.LENGTH_LONG).show();
    }

    private void showError(String message) {
        updateStatusMessage("⚠ " + message, StatusType.ERROR);
        animationManager.shakeView(statusCard);
    }

    private void requestPermissions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_PERMISSIONS);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void startAmbientAnimations() {
        // Pulse shield icon
        ValueAnimator pulseAnim = ValueAnimator.ofFloat(1f, 1.05f, 1f);
        pulseAnim.setDuration(2500);
        pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnim.addUpdateListener(animator -> {
            float val = (float) animator.getAnimatedValue();
            if (ivShield != null) {
                ivShield.setScaleX(val);
                ivShield.setScaleY(val);
            }
        });
        pulseAnim.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }

    enum StatusType { IDLE, INFO, PROCESSING, SUCCESS, ERROR }
}
