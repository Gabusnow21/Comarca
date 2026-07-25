package com.gabus.dev.comarca.ui.combat;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.gabus.dev.comarca.R;
import com.gabus.dev.comarca.audio.CombatSoundManager;
import com.gabus.dev.comarca.databinding.FragmentCombatBinding;
import com.gabus.dev.comarca.domain.model.Card;
import com.gabus.dev.comarca.domain.model.CombatState;
import com.gabus.dev.comarca.domain.model.Enemy;
import com.gabus.dev.comarca.domain.model.Player;
import com.gabus.dev.comarca.ui.animations.CombatAnimator;
import com.gabus.dev.comarca.ui.components.CardViewCustom;
import com.gabus.dev.comarca.ui.components.DamageFlashView;
import com.gabus.dev.comarca.ui.components.HealthBarView;
import com.gabus.dev.comarca.ui.components.ManaBarView;
import com.gabus.dev.comarca.ui.components.ManaParticleView;

import java.util.ArrayList;
import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CombatFragment extends Fragment {

    private FragmentCombatBinding binding;
    private CombatViewModel viewModel;
    private HandAdapter handAdapter;
    private volatile boolean isObserving = true;
    private CombatSoundManager soundManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCombatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(CombatViewModel.class);

        soundManager = CombatSoundManager.getInstance(requireContext());

        setupHandRecyclerView();
        setupEndTurnButton();
        observeCombatState();
        startDemoCombat();
    }

    private void setupHandRecyclerView() {
        handAdapter = new HandAdapter();
        binding.rvHand.setLayoutManager(new LinearLayoutManager(
                requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvHand.setAdapter(handAdapter);

        handAdapter.setOnCardClickListener((card, position) -> {
            handAdapter.setSelectedPosition(position);
            soundManager.play(CombatSoundManager.SoundType.CARD_SELECT);
            viewModel.playCard(card);
        });
    }

    private void setupEndTurnButton() {
        binding.btnEndTurn.setOnClickListener(v -> {
            ObjectAnimator animator = ObjectAnimator.ofFloat(v, "translationY", 0f, 6f);
            animator.setDuration(100);
            animator.setInterpolator(new AccelerateDecelerateInterpolator());
            animator.start();

            v.postDelayed(() -> {
                ObjectAnimator returnAnim = ObjectAnimator.ofFloat(v, "translationY", 6f, 0f);
                returnAnim.setDuration(100);
                returnAnim.start();
            }, 100);

            soundManager.play(CombatSoundManager.SoundType.BUTTON_CLICK);
            viewModel.endTurn();
        });
    }

    private void observeCombatState() {
        new Thread(() -> {
            while (isObserving) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    break;
                }
                if (viewModel.combatState.getValue() != null && binding != null) {
                    requireActivity().runOnUiThread(() -> updateUI(viewModel.combatState.getValue()));
                }
            }
        }).start();
    }

    private void updateUI(CombatState state) {
        if (state == null || state.isGameOver() || binding == null) {
            if (state != null && binding != null) {
                showGameOver(state);
            }
            return;
        }

        Enemy enemy = state.getEnemy();
        binding.tvEnemyName.setText(enemy.getName());
        binding.hpBarEnemy.setMax(enemy.getMaxHP());
        binding.hpBarEnemy.setProgress(enemy.getCurrentHP());

        binding.tvEnemyIntentValue.setText(String.valueOf(enemy.getAttackPower()));

        Player player = state.getPlayer();

        binding.tvManaCount.setText(String.format("%d/%d", player.getCurrentMana(), player.getMaxMana()));
        updateManaGems(player.getCurrentMana(), player.getMaxMana());

        handAdapter.submitList(player.getHand());

        binding.tvTurnCount.setText(getString(R.string.combat_turn_count, state.getTurnCount()));

        if (state.getLastActionMessage() != null && !state.getLastActionMessage().isEmpty()) {
            binding.tvActionMessage.setText(state.getLastActionMessage());
            binding.tvActionMessage.setVisibility(View.VISIBLE);

            if (state.getLastActionMessage().contains("daño")) {
                binding.damageFlash.flashDamage();
                CombatAnimator.animateShake(binding.hpBarEnemy, 8f, 400);
                soundManager.play(CombatSoundManager.SoundType.ATTACK);
            }

            binding.tvActionMessage.postDelayed(() -> {
                if (binding != null) {
                    binding.tvActionMessage.setVisibility(View.GONE);
                }
            }, 2000);
        }

        binding.btnEndTurn.setEnabled(state.getCurrentPhase() == CombatState.Phase.PLAYER_TURN);
    }

    private void updateManaGems(int current, int max) {
        LinearLayout container = binding.manaGemsContainer;
        container.removeAllViews();

        for (int i = 0; i < max; i++) {
            View gem = new View(requireContext());
            int size = getResources().getDimensionPixelSize(R.dimen.mana_gem_size);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(4, 0, 4, 0);
            gem.setLayoutParams(params);

            if (i < current) {
                gem.setBackgroundResource(R.drawable.bg_mana_gem);
            } else {
                gem.setBackgroundResource(R.drawable.bg_mana_gem_inactive);
            }

            gem.setRotation(45f);

            final int gemIndex = i;
            if (i >= current) {
                gem.postDelayed(() -> {
                    if (binding != null) {
                        CombatAnimator.animateManaUse(gem);
                    }
                }, 100);
            }

            container.addView(gem);
        }
    }

    private void showGameOver(CombatState state) {
        if (state.getCurrentPhase() == CombatState.Phase.VICTORY) {
            binding.tvActionMessage.setText(R.string.combat_victory);
            CombatAnimator.animateVictory(binding.tvActionMessage);
            soundManager.play(CombatSoundManager.SoundType.VICTORY);
        } else {
            binding.tvActionMessage.setText(R.string.combat_defeat);
            CombatAnimator.animatePulse(binding.tvActionMessage, 1.2f, 600);
            soundManager.play(CombatSoundManager.SoundType.DEFEAT);
        }
        binding.tvActionMessage.setVisibility(View.VISIBLE);
        binding.btnEndTurn.setEnabled(false);
    }

    private void startDemoCombat() {
        Player player = new Player(80, 3);
        List<Card> deck = new ArrayList<>();
        deck.add(new Card(1, "Strike", 1, 1, 3, 0, "Golpe básico", null, 0));
        deck.add(new Card(2, "Defend", 2, 1, 0, 5, "Defensa sólida", null, 0));
        deck.add(new Card(3, "Quick Hit", 1, 1, 2, 0, "Golpe rápido", null, 0));
        deck.add(new Card(4, "Power Strike", 3, 2, 6, 0, "Golpe poderoso", null, 0));
        deck.add(new Card(5, "Shield Wall", 2, 2, 1, 6, "Muro de escudos", null, 0));
        deck.add(new Card(6, "Heal", 2, 1, 0, 3, "Curación menor", null, 0));
        player.setDeck(deck);

        for (int i = 0; i < 3 && i < deck.size(); i++) {
            player.getHand().add(deck.get(i));
        }

        Enemy enemy = new Enemy("Cave Ogre", 50, 10, 2, Enemy.EnemyPattern.AGGRESSIVE);

        viewModel.startCombat(player, enemy);

        binding.ivEnemyAvatar.post(() -> {
            CombatAnimator.animateEnemyAppear(binding.ivEnemyAvatar);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        isObserving = false;
        binding = null;
    }
}
