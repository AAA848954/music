package com.example.musicrecommend.recommend;

import com.example.musicrecommend.dto.RelateDTO;
import com.google.common.collect.Lists;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author wsp
 * @version 1.0
 * {@code @description:}
 * @since 2025-07-14
 */
public class CoreMath {
    public List<Integer> recommend(Integer userId, List<RelateDTO> list) {
        Map<Double, Integer> distances = computeNearestNeighbor(userId, list);
        if (distances.isEmpty()) {
            return Collections.emptyList();
        }
        Integer nearest = null;
        Iterator<Integer> iterator = distances.values().iterator();
        if (iterator.hasNext()) {
            nearest = iterator.next();
        } else {
            return Collections.emptyList();
        }
        Map<Integer, List<RelateDTO>> userMap = list.stream()
                .collect(Collectors.groupingBy(RelateDTO::getUserId));
        List<Integer> neighborItemList = Optional.ofNullable(userMap.get(nearest))
                .map(l -> l.stream().map(RelateDTO::getProductId).collect(Collectors.toList()))
                .orElse(Collections.emptyList());
        List<Integer> userItemList = Optional.ofNullable(userMap.get(userId))
                .map(l -> l.stream().map(RelateDTO::getProductId).collect(Collectors.toList()))
                .orElse(Collections.emptyList());
        List<Integer> recommendList = new ArrayList<>();
        for (Integer item : neighborItemList) {
            if (!userItemList.contains(item)) {
                recommendList.add(item);
            }
        }
        Collections.sort(recommendList);
        return recommendList;
    }
    private Map<Double, Integer> computeNearestNeighbor(Integer userId, List<RelateDTO> list) {
        Map<Integer, List<RelateDTO>> userMap = list.stream()
                .collect(Collectors.groupingBy(RelateDTO::getUserId));

        Map<Double, Integer> distances = new TreeMap<>();

        userMap.forEach((k, v) -> {
            if (k.intValue() != userId.intValue()) {
                List<RelateDTO> currentUserData = userMap.get(userId);
                if (currentUserData == null || currentUserData.isEmpty()) {
                    return;  // 用户没有评分数据，不计算相似度
                }

                double distance = pearson_dis(v, currentUserData);
                distances.put(distance, k);
            }
        });

        return distances;
    }
    private double pearson_dis(List<RelateDTO> xList, List<RelateDTO> yList) {
        List<Integer> xs= Lists.newArrayList();
        List<Integer> ys= Lists.newArrayList();
        xList.forEach(x->{
            yList.forEach(y->{
                if(x.getProductId().intValue() == y.getProductId().intValue()){
                    xs.add(x.getIndex());
                    ys.add(y.getIndex());
                }
            });
        });
        return getRelate(xs,ys);
    }
    public static Double getRelate(List<Integer> xs, List<Integer> ys){
        int n=xs.size();
        double Ex= xs.stream().mapToDouble(x->x).sum();
        double Ey=ys.stream().mapToDouble(y->y).sum();
        double Ex2=xs.stream().mapToDouble(x-> Math.pow(x,2)).sum();
        double Ey2=ys.stream().mapToDouble(y-> Math.pow(y,2)).sum();
        double Exy= IntStream.range(0,n).mapToDouble(i->xs.get(i)*ys.get(i)).sum();
        double numerator=Exy-Ex*Ey/n;
        double denominator= Math.sqrt((Ex2- Math.pow(Ex,2)/n)*(Ey2- Math.pow(Ey,2)/n));
        if (denominator==0) {
            return 0.0;
        }
        return numerator/denominator;
    }
}
