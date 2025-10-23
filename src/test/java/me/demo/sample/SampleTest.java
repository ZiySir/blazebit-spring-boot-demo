/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright Blazebit
 */

package me.demo.sample;

import java.util.*;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import me.demo.Application;
import me.demo.model.Cat;
import me.demo.model.Person;
import me.demo.view.CatSimpleView;
import me.demo.repository.CatSimpleViewRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.*;
import org.springframework.context.annotation.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import com.blazebit.persistence.integration.view.spring.EnableEntityViews;
import com.blazebit.persistence.spring.data.repository.config.EnableBlazeRepositories;
import com.blazebit.persistence.CriteriaBuilderFactory;
import com.blazebit.persistence.CriteriaBuilder;
import com.blazebit.persistence.view.EntityViewManager;
import com.blazebit.persistence.view.EntityViewSetting;

@SpringBootTest(classes = Application.class)
@Transactional
public class SampleTest {

    private static final Logger log = LoggerFactory.getLogger(SampleTest.class);

    @Autowired
    protected EntityManager em;
    
    @Autowired
    protected CriteriaBuilderFactory criteriaBuilderFactory;
    
    @Autowired
    protected EntityViewManager entityViewManager;

    @BeforeEach
    public void init() {
        Person p1 = new Person("P1");
        Person p2 = new Person("P2");
        Person p3 = new Person("P3");
        em.persist(p1);
        em.persist(p2);
        em.persist(p3);

        Cat c1 = new Cat("C1", 1, p2);
        Cat c2 = new Cat("C2", 2, p2);
        Cat c3 = new Cat("C3", 4, p2);

        Cat c4 = new Cat("C4", 6, p3);

        Cat c5 = new Cat("C5", 8, null);
        Cat c6 = new Cat("C6", 7, null);

        em.persist(c1);
        em.persist(c2);
        em.persist(c3);
        em.persist(c4);
        em.persist(c5);
        em.persist(c6);

        c1.setMother(c3);
        c3.getKittens().add(c1);

        c1.setFather(c5);
        c5.getKittens().add(c1);

        c2.setMother(c3);
        c3.getKittens().add(c2);

        c2.setFather(c6);
        c6.getKittens().add(c2);

        c4.setFather(c6);
        c6.getKittens().add(c4);
        em.flush();
    }

    @Autowired
    private CatSimpleViewRepository catSimpleViewRepository;

    @Test
    public void sampleTest() {
        final Iterable<CatSimpleView> listIterable = catSimpleViewRepository.findAll();
        final List<CatSimpleView> list = new ArrayList<>();
        listIterable.forEach(list::add);
        list.forEach(view -> {
            log.info("{}", view);
        });
        Assertions.assertEquals(6, list.size());
    }

    @Test
    public void fluentQueryTest() {
        // 使用Blaze Persistence的流式API结合EntityView查询所有Cat记录
        CriteriaBuilder<Cat> cb = criteriaBuilderFactory.create(em, Cat.class);
        EntityViewSetting<CatSimpleView, CriteriaBuilder<CatSimpleView>> setting = EntityViewSetting.create(CatSimpleView.class);
        CriteriaBuilder<CatSimpleView> cbView = entityViewManager.applySetting(setting, cb);
        
        List<CatSimpleView> cats = cbView
                .orderByAsc("id")
                .getResultList();
        
        Assertions.assertEquals(6, cats.size());
        
        // 验证数据正确性
        List<String> catNames = cats.stream().map(CatSimpleView::getName).toList();
        Assertions.assertTrue(catNames.contains("C1"));
        Assertions.assertTrue(catNames.contains("C2"));
        Assertions.assertTrue(catNames.contains("C3"));
        Assertions.assertTrue(catNames.contains("C4"));
        Assertions.assertTrue(catNames.contains("C5"));
        Assertions.assertTrue(catNames.contains("C6"));
        
        cats.forEach(view -> {
            log.info("Cat: {}", view);
        });
    }
}