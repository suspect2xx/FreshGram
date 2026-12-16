package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.text.InputType;
import android.text.TextUtils;
import android.text.method.DigitsKeyListener;
import android.util.TypedValue;
import android.view.View;
import android.widget.LinearLayout;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FlagSecureReason;
import org.telegram.messenger.FreshGramConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BulletinFactory;
import org.telegram.ui.Components.EditTextBoldCursor;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;

import java.util.ArrayList;

public class FreshGramSecurityActivity extends FreshGramBasePreferencesActivity {

    private static final int ITEM_EXTRA_LOCK = 1;
    private static final int ITEM_CHANGE_EXTRA_LOCK = 2;
    private static final int ITEM_LOCK_ON_BG = 3;
    private static final int ITEM_FAKE_PASSCODE = 9;
    private static final int ITEM_CHANGE_FAKE_PASSCODE = 10;
    private static final int ITEM_DISABLE_SCREENSHOTS = 4;
    private static final int ITEM_HIDE_PHONE = 5;
    private static final int ITEM_PASSCODE = 6;
    private static final int ITEM_2FA = 7;
    private static final int ITEM_SESSIONS = 8;

    private boolean needsRebuild;

    @Override
    public void onFragmentDestroy() {
        if (needsRebuild && parentLayout != null) {
            parentLayout.rebuildAllFragmentViews(false, false);
        }
        super.onFragmentDestroy();
    }

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.Security);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.Security)));

        final UItem extraLock = switchItem(ITEM_EXTRA_LOCK, R.string.ExtraLockPassword, FreshGramConfig.extraLockEnabled.get());
        extraLock.subtext = getString(R.string.ExtraLockPasswordInfo);
        items.add(extraLock);

        if (FreshGramConfig.extraLockEnabled.get()) {
            items.add(UItem.asButton(ITEM_CHANGE_EXTRA_LOCK, getString(R.string.ChangeExtraLockPassword)));
            items.add(switchItem(ITEM_LOCK_ON_BG, R.string.LockOnBackground, FreshGramConfig.extraLockOnResume.get()));

            final UItem fakePasscode = switchItem(ITEM_FAKE_PASSCODE, R.string.FakePasscode, FreshGramConfig.fakePasscodeEnabled.get());
            fakePasscode.subtext = getString(R.string.FakePasscodeInfo);
            items.add(fakePasscode);
            if (FreshGramConfig.fakePasscodeEnabled.get()) {
                items.add(UItem.asButton(ITEM_CHANGE_FAKE_PASSCODE, getString(R.string.ChangeFakePasscode)));
            }
        }

        final UItem screenshots = switchItem(ITEM_DISABLE_SCREENSHOTS, R.string.DisableScreenshots, FreshGramConfig.disableScreenshots.get());
        screenshots.subtext = getString(R.string.DisableScreenshotsInfo);
        items.add(screenshots);

        items.add(switchItem(ITEM_HIDE_PHONE, R.string.HidePhoneNumber, FreshGramConfig.hidePhoneNumber.get()));
        items.add(UItem.asShadow(getString(R.string.SecurityInfo)));

        items.add(UItem.asHeader(getString(R.string.SystemProtection)));
        items.add(UItem.asButton(ITEM_PASSCODE, getString(R.string.PasscodeAndBiometrics)));
        items.add(UItem.asButton(ITEM_2FA, getString(R.string.TwoStepVerificationShort)));
        items.add(UItem.asButton(ITEM_SESSIONS, getString(R.string.ActiveSessions)));
        items.add(UItem.asShadow(null));
    }

    @Override
    protected void onItemClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ITEM_EXTRA_LOCK:
                if (FreshGramConfig.extraLockEnabled.get()) {
                    FreshGramConfig.extraLockEnabled.set(false);
                    FreshGramConfig.fakePasscodeActive = false;
                    refresh();
                } else {
                    showSetPasswordDialog(true, false);
                }
                break;
            case ITEM_CHANGE_EXTRA_LOCK:
                showSetPasswordDialog(false, false);
                break;
            case ITEM_FAKE_PASSCODE:
                if (FreshGramConfig.fakePasscodeEnabled.get()) {
                    FreshGramConfig.fakePasscodeEnabled.set(false);
                    FreshGramConfig.fakePasscodeActive = false;
                    refresh();
                } else {
                    showSetPasswordDialog(true, true);
                }
                break;
            case ITEM_CHANGE_FAKE_PASSCODE:
                showSetPasswordDialog(false, true);
                break;
            case ITEM_LOCK_ON_BG:
                FreshGramConfig.extraLockOnResume.set(!FreshGramConfig.extraLockOnResume.get());
                refresh();
                break;
            case ITEM_DISABLE_SCREENSHOTS:
                FreshGramConfig.disableScreenshots.set(!FreshGramConfig.disableScreenshots.get());
                if (getParentActivity() != null) {
                    FlagSecureReason.updateWindowSecure(getParentActivity().getWindow());
                }
                refresh();
                break;
            case ITEM_HIDE_PHONE:
                FreshGramConfig.hidePhoneNumber.set(!FreshGramConfig.hidePhoneNumber.get());
                needsRebuild = true;
                refresh();
                break;
            case ITEM_PASSCODE:
                presentFragment(new PasscodeActivity(PasscodeActivity.TYPE_SETUP_CODE));
                break;
            case ITEM_2FA:
                presentFragment(new TwoStepVerificationActivity());
                break;
            case ITEM_SESSIONS:
                presentFragment(new SessionsActivity(0));
                break;
            default:
                break;
        }
    }

    private void showSetPasswordDialog(boolean enableOnSave, boolean isFake) {
        if (getParentActivity() == null) {
            return;
        }
        final LinearLayout container = new LinearLayout(getParentActivity());
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(8), AndroidUtilities.dp(24), 0);

        final EditTextBoldCursor pass1 = new EditTextBoldCursor(getParentActivity());
        pass1.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        pass1.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        pass1.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        pass1.setHint(getString(R.string.EnterExtraPasswordHint));
        pass1.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pass1.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
        pass1.setSingleLine(true);
        container.addView(pass1, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 44, 0, 0, 0, 10));

        final EditTextBoldCursor pass2 = new EditTextBoldCursor(getParentActivity());
        pass2.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        pass2.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        pass2.setHintTextColor(Theme.getColor(Theme.key_dialogTextHint));
        pass2.setHint(getString(R.string.ConfirmExtraPasswordHint));
        pass2.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        pass2.setKeyListener(DigitsKeyListener.getInstance("0123456789"));
        pass2.setSingleLine(true);
        container.addView(pass2, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, 44));

        final AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity());
        builder.setTitle(getString(isFake ? R.string.SetFakePasscodeTitle : R.string.SetExtraPasswordTitle));
        builder.setView(container);
        builder.setPositiveButton(getString(R.string.Done), null);
        builder.setNegativeButton(getString(R.string.Cancel), null);
        final AlertDialog dialog = builder.create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            final String p1 = pass1.getText() != null ? pass1.getText().toString() : "";
            final String p2 = pass2.getText() != null ? pass2.getText().toString() : "";
            if (p1.length() < 4) {
                AndroidUtilities.shakeView(pass1);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.ExtraPasswordTooShort)).show();
                return;
            }
            if (!TextUtils.equals(p1, p2)) {
                AndroidUtilities.shakeView(pass2);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.ExtraPasswordMismatch)).show();
                return;
            }
            if (isFake && FreshGramConfig.verifyExtraPin(p1)) {
                AndroidUtilities.shakeView(pass1);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.FakePasscodeMustDiffer)).show();
                return;
            }
            if (!isFake && FreshGramConfig.verifyFakePin(p1)) {
                AndroidUtilities.shakeView(pass1);
                BulletinFactory.of(this).createSimpleBulletin(R.raw.error, getString(R.string.FakePasscodeMustDiffer)).show();
                return;
            }
            if (isFake) {
                FreshGramConfig.fakePasscodeHash.set(FreshGramConfig.hashPin(p1));
                if (enableOnSave) {
                    FreshGramConfig.fakePasscodeEnabled.set(true);
                }
            } else {
                FreshGramConfig.extraLockHash.set(FreshGramConfig.hashPin(p1));
                if (enableOnSave) {
                    FreshGramConfig.extraLockEnabled.set(true);
                }
                LaunchActivity.markExtraLockUnlocked();
            }
            dialog.dismiss();
            refresh();
        });
    }
}
