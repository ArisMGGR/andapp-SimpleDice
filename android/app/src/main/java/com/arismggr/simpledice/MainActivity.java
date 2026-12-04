package com.arismggr.simpledice;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int MIN_DICE = 1;
    private static final int MAX_DICE = 5;
    private static final int MAX_PER_ROW = 3;
    private static final float SINGLE_DIE_WEIGHT_SUM = 1.6f;
    private static final int DIE_GAP_DP = 8;

    // Roll animation: the faces shuffle a few times before settling.
    private static final int SHUFFLE_STEPS = 8;
    private static final long SHUFFLE_INTERVAL_MS = 50;
    private static final float SHUFFLE_TILT_DEG = 8f;

    private static final String STATE_VALUES = "values";

    private final DiceRoller roller = new DiceRoller();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final List<DieView> dice = new ArrayList<>();

    private LinearLayout diceArea;
    private TextView txtCount;
    private TextView txtTotal;
    private MaterialButton btnAdd;
    private MaterialButton btnRemove;
    private MaterialButton btnRoll;
    private MaterialButton btnMute;
    private DiceSound sound;

    private boolean rolling = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        applySystemBarInsets(findViewById(R.id.root));

        diceArea = findViewById(R.id.diceArea);
        txtCount = findViewById(R.id.txtCount);
        txtTotal = findViewById(R.id.txtTotal);
        btnAdd = findViewById(R.id.btnAdd);
        btnRemove = findViewById(R.id.btnRemove);
        btnRoll = findViewById(R.id.btnRoll);
        btnMute = findViewById(R.id.btnMute);

        sound = new DiceSound(this);
        btnMute.setOnClickListener(v -> {
            sound.setMuted(!sound.isMuted());
            updateMuteButton();
        });
        updateMuteButton();

        int[] values = savedInstanceState != null ? savedInstanceState.getIntArray(STATE_VALUES) : null;
        if (!isRestorable(values)) {
            values = new int[]{roller.roll()};
        }
        for (int v : values) {
            DieView die = new DieView(this);
            die.setValue(v);
            dice.add(die);
        }

        btnAdd.setOnClickListener(v -> addDie());
        btnRemove.setOnClickListener(v -> removeDie());
        btnRoll.setOnClickListener(this::roll);
        diceArea.setOnClickListener(this::roll);

        // Die size depends on the dice area's size, so re-layout whenever it changes (first draw, rotation).
        diceArea.addOnLayoutChangeListener((v, l, t, r, b, ol, ot, or, ob) -> {
            if (r - l != or - ol || b - t != ob - ot) v.post(this::layoutDice);
        });
        updateControls();
    }

    /** True if a saved dice array has an allowed count and every value is a real die face. */
    static boolean isRestorable(int[] values) {
        if (values == null || values.length < MIN_DICE || values.length > MAX_DICE) return false;
        for (int v : values) {
            if (v < 1 || v > DiceRoller.SIDES) return false;
        }
        return true;
    }

    /** Android 15+ draws edge-to-edge: keep the layout's own padding and add the status/nav bar space. */
    private static void applySystemBarInsets(View root) {
        int left = root.getPaddingLeft();
        int top = root.getPaddingTop();
        int right = root.getPaddingRight();
        int bottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        int[] values = new int[dice.size()];
        for (int i = 0; i < values.length; i++) {
            values[i] = dice.get(i).getValue();
        }
        outState.putIntArray(STATE_VALUES, values);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        sound.release();
        super.onDestroy();
    }

    private void addDie() {
        if (rolling || dice.size() >= MAX_DICE) return;
        DieView die = new DieView(this);
        die.setValue(roller.roll());
        dice.add(die);
        layoutDice();
        updateControls();
    }

    private void removeDie() {
        if (rolling || dice.size() <= MIN_DICE) return;
        dice.remove(dice.size() - 1);
        layoutDice();
        updateControls();
    }

    private void roll(View source) {
        if (rolling) return;
        rolling = true;
        updateControls();
        source.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
        sound.playRoll(dice.size());
        shuffleStep(0);
    }

    /** Shows random faces a few times, then the final (also random) result. */
    private void shuffleStep(int step) {
        if (step < SHUFFLE_STEPS) {
            float tilt = (step % 2 == 0 ? 1 : -1) * SHUFFLE_TILT_DEG;
            for (DieView die : dice) {
                die.setValue(roller.roll());
                die.setRotation(tilt);
            }
            handler.postDelayed(() -> shuffleStep(step + 1), SHUFFLE_INTERVAL_MS);
            return;
        }
        // Final result: each die gets one fresh, independent roll.
        for (DieView die : dice) {
            die.setValue(roller.roll());
            die.setRotation(0f);
        }
        rolling = false;
        updateControls();
        // CONFIRM exists only from Android 11 (API 30); older versions get the same tap as the roll start.
        diceArea.performHapticFeedback(Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
    }

    /** Arranges dice in rows: 1, 2, 3, 2+2, 3+2. Every die gets the same size. */
    private void layoutDice() {
        for (DieView die : dice) {
            ViewGroup parent = (ViewGroup) die.getParent();
            if (parent != null) parent.removeView(die);
        }
        diceArea.removeAllViews();

        int count = dice.size();
        int rows = (count + MAX_PER_ROW - 1) / MAX_PER_ROW;
        int perRow = (count + rows - 1) / rows;
        int gap = Math.round(getResources().getDisplayMetrics().density * DIE_GAP_DP);

        // One size for every die: fits both the width (per row) and the height (all rows).
        // A lone die would fill the whole width, so it is treated as if the row held more.
        float slots = Math.max(perRow, SINGLE_DIE_WEIGHT_SUM);
        int byWidth = (int) (diceArea.getWidth() / slots) - 2 * gap;
        int byHeight = diceArea.getHeight() / rows - 2 * gap;
        int size = Math.max(0, Math.min(byWidth, byHeight));

        int index = 0;
        for (int r = 0; r < rows; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            diceArea.addView(row, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));

            for (int c = 0; c < perRow && index < count; c++, index++) {
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(size, size);
                p.setMargins(gap, gap, gap, gap);
                row.addView(dice.get(index), p);
            }
        }
    }

    private void updateMuteButton() {
        boolean muted = sound.isMuted();
        btnMute.setIconResource(muted ? R.drawable.ic_volume_off : R.drawable.ic_volume_on);
        btnMute.setContentDescription(getString(muted ? R.string.unmute : R.string.mute));
    }

    private void updateControls() {
        txtCount.setText(getString(R.string.dice_count, dice.size(), MAX_DICE));
        int total = 0;
        for (DieView die : dice) total += die.getValue();
        txtTotal.setText(rolling ? "" : getString(R.string.total, total));

        btnAdd.setEnabled(!rolling && dice.size() < MAX_DICE);
        btnRemove.setEnabled(!rolling && dice.size() > MIN_DICE);
        btnAdd.setAlpha(btnAdd.isEnabled() ? 1f : 0.4f);
        btnRemove.setAlpha(btnRemove.isEnabled() ? 1f : 0.4f);
        btnRoll.setEnabled(!rolling);
        diceArea.setClickable(!rolling);
    }
}
