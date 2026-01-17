package com.quick_pay.reward_service.controller;

import com.quick_pay.reward_service.entity.Reward;
import com.quick_pay.reward_service.service.RewardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }


    @GetMapping
    public List<Reward> getAllRewards() {
        return rewardService.retrieveAllRewards();
    }

    @GetMapping("/user/{userId}")
    public List<Reward> retrieveByUserId(@PathVariable Long userId) {
        return rewardService.getRewardsByUserId(userId);
    }
}
