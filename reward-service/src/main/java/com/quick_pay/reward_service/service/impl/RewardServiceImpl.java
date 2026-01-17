package com.quick_pay.reward_service.service.impl;

import com.quick_pay.reward_service.entity.Reward;
import com.quick_pay.reward_service.repository.RewardRepository;
import com.quick_pay.reward_service.service.RewardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RewardServiceImpl implements RewardService {

    @Autowired
    private RewardRepository rewardRepository;


    @Override
    public Reward sendReward(Reward reward) {
        reward.setSentAt(LocalDateTime.now());
        return rewardRepository.save(reward);
    }

    @Override
    public List<Reward> retrieveAllRewards() {
        return rewardRepository.findAll();
    }

    @Override
    public List<Reward> getRewardsByUserId(Long userId) {
        return rewardRepository.findByUserId(userId);
    }
}
