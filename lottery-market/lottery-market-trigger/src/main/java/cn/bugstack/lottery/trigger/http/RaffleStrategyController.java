package cn.bugstack.lottery.trigger.http;

import cn.bugstack.lottery.api.IRaffleStrategyService;
import cn.bugstack.lottery.api.dto.*;
import cn.bugstack.lottery.domain.strategy.model.entity.RaffleAwardEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.RaffleFactorEntity;
import cn.bugstack.lottery.domain.strategy.model.entity.StrategyAwardEntity;
import cn.bugstack.lottery.domain.strategy.model.valobj.RuleWeightVO;
import cn.bugstack.lottery.domain.strategy.service.IRaffleAward;
import cn.bugstack.lottery.domain.strategy.service.IRaffleRule;
import cn.bugstack.lottery.domain.strategy.service.IRaffleStrategy;
import cn.bugstack.types.enums.ResponseCode;
import cn.bugstack.types.exception.AppException;
import cn.bugstack.types.response.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/lottery/strategy/")
public class RaffleStrategyController implements IRaffleStrategyService {

    @Resource
    private IRaffleStrategy raffleStrategy;
    @Resource
    private IRaffleAward raffleAward;
    @Resource
    private IRaffleRule raffleRule;

    @PostMapping("raffle")
    @Override
    public Response<RaffleStrategyResponseDTO> raffle(@RequestBody RaffleStrategyRequestDTO request) {
        try {
            log.info("随机抽奖开始 strategyId: {}", request.getStrategyId());
            RaffleAwardEntity raffleAwardEntity = raffleStrategy.performRaffle(RaffleFactorEntity.builder()
                    .userId(request.getUserId() != null ? request.getUserId() : "system")
                    .strategyId(request.getStrategyId())
                    .build());
            RaffleStrategyResponseDTO responseDTO = RaffleStrategyResponseDTO.builder()
                    .userId(request.getUserId())
                    .strategyId(request.getStrategyId())
                    .awardId(raffleAwardEntity.getAwardId())
                    .awardTitle(raffleAwardEntity.getAwardTitle())
                    .awardConfig(raffleAwardEntity.getAwardConfig())
                    .sort(raffleAwardEntity.getSort())
                    .build();
            return Response.success(responseDTO);
        } catch (AppException e) {
            log.error("随机抽奖失败 strategyId：{} {}", request.getStrategyId(), e.getInfo());
            return Response.error(e.getCode(), e.getInfo());
        } catch (Exception e) {
            log.error("随机抽奖失败 strategyId：{}", request.getStrategyId(), e);
            return Response.error(ResponseCode.UN_ERROR);
        }
    }

    @GetMapping("award_list")
    @Override
    public Response<RaffleAwardListResponseDTO> queryRaffleAwardList(@RequestBody RaffleAwardListRequestDTO request) {
        try {
            log.info("查询抽奖奖品列表开始 strategyId:{}", request.getStrategyId());
            List<StrategyAwardEntity> awards = raffleAward.queryRaffleStrategyAwardList(request.getStrategyId());
            List<StrategyAwardDTO> dtoList = new ArrayList<>();
            for (StrategyAwardEntity award : awards) {
                dtoList.add(StrategyAwardDTO.builder()
                        .awardId(award.getAwardId())
                        .awardTitle(award.getAwardTitle())
                        .awardCount(award.getAwardCount())
                        .awardRate(award.getAwardRate())
                        .sort(award.getSort())
                        .build());
            }
            RaffleAwardListResponseDTO responseDTO = RaffleAwardListResponseDTO.builder()
                    .strategyAwardList(dtoList)
                    .build();
            return Response.success(responseDTO);
        } catch (Exception e) {
            log.error("查询抽奖奖品列表失败 strategyId:{}", request.getStrategyId(), e);
            return Response.error(ResponseCode.UN_ERROR);
        }
    }

    @GetMapping("query_rule_weight")
    @Override
    public Response<RaffleStrategyRuleWeightResponseDTO> queryRaffleStrategyRuleWeight(
            @RequestBody RaffleStrategyRuleWeightRequestDTO request) {
        try {
            log.info("查询抽奖策略权重规则配置开始 strategyId:{}", request.getStrategyId());
            List<RuleWeightVO> ruleWeightVOList = raffleRule.queryAwardRuleWeight(request.getStrategyId());
            List<RaffleStrategyRuleWeightResponseDTO.RuleWeight> ruleWeights = new ArrayList<>();
            for (RuleWeightVO vo : ruleWeightVOList) {
                List<RaffleStrategyRuleWeightResponseDTO.StrategyAward> awards = new ArrayList<>();
                if (vo.getAwardList() != null) {
                    for (RuleWeightVO.Award a : vo.getAwardList()) {
                        awards.add(RaffleStrategyRuleWeightResponseDTO.StrategyAward.builder()
                                .awardId(a.getAwardId())
                                .awardTitle(a.getAwardTitle())
                                .build());
                    }
                }
                ruleWeights.add(RaffleStrategyRuleWeightResponseDTO.RuleWeight.builder()
                        .weight(vo.getWeight())
                        .strategyAwards(awards)
                        .build());
            }
            RaffleStrategyRuleWeightResponseDTO responseDTO = RaffleStrategyRuleWeightResponseDTO.builder()
                    .ruleWeightList(ruleWeights)
                    .build();
            return Response.success(responseDTO);
        } catch (Exception e) {
            log.error("查询抽奖策略权重规则配置失败 strategyId:{}", request.getStrategyId(), e);
            return Response.error(ResponseCode.UN_ERROR);
        }
    }

}