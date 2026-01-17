package com.quick_pay.reward_service.service;

import com.quick_pay.reward_service.entity.Reward;

import java.util.List;

public interface RewardService {

    Reward sendReward(Reward reward);

    List<Reward> retrieveAllRewards();

    List<Reward> getRewardsByUserId(Long userId);
}
