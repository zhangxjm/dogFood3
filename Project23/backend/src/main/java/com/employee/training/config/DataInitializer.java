package com.employee.training.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.employee.training.entity.*;
import com.employee.training.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final CourseCategoryService courseCategoryService;
    private final CourseService courseService;
    private final QuestionBankService questionBankService;
    private final ExamPaperService examPaperService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("开始初始化数据...");
        
        initAdminUser();
        initEmployeeUser();
        initCourseCategories();
        initSampleCourses();
        initSampleQuestions();
        initSampleExamPaper();
        
        log.info("数据初始化完成！");
    }

    private void initAdminUser() {
        User admin = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "admin"));
        
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRealName("系统管理员");
            admin.setEmail("admin@example.com");
            admin.setPhone("13800138000");
            admin.setRole(User.ROLE_ADMIN);
            admin.setStatus(1);
            userService.save(admin);
            log.info("创建管理员用户: admin / admin123");
        } else {
            log.info("管理员用户已存在，跳过创建");
        }
    }

    private void initEmployeeUser() {
        User employee = userService.getOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, "employee"));
        
        if (employee == null) {
            employee = new User();
            employee.setUsername("employee");
            employee.setPassword(passwordEncoder.encode("123456"));
            employee.setRealName("张三");
            employee.setEmail("employee@example.com");
            employee.setPhone("13800138001");
            employee.setRole(User.ROLE_USER);
            employee.setStatus(1);
            userService.save(employee);
            log.info("创建员工用户: employee / 123456");
        } else {
            log.info("员工用户已存在，跳过创建");
        }
    }

    private void initCourseCategories() {
        long count = courseCategoryService.count();
        if (count > 0) {
            log.info("课程分类已存在，跳过创建");
            return;
        }

        List<CourseCategory> categories = Arrays.asList(
                createCategory("技术培训", 0L, 1),
                createCategory("管理培训", 0L, 2),
                createCategory("安全培训", 0L, 3)
        );
        courseCategoryService.saveBatch(categories);
        
        CourseCategory techParent = categories.get(0);
        CourseCategory manageParent = categories.get(1);
        CourseCategory safetyParent = categories.get(2);

        List<CourseCategory> subCategories = Arrays.asList(
                createCategory("Java开发", techParent.getId(), 1),
                createCategory("前端开发", techParent.getId(), 2),
                createCategory("数据库", techParent.getId(), 3),
                createCategory("项目管理", manageParent.getId(), 1),
                createCategory("团队管理", manageParent.getId(), 2),
                createCategory("生产安全", safetyParent.getId(), 1),
                createCategory("信息安全", safetyParent.getId(), 2)
        );
        courseCategoryService.saveBatch(subCategories);
        
        log.info("创建课程分类完成");
    }

    private CourseCategory createCategory(String name, Long parentId, int sort) {
        CourseCategory category = new CourseCategory();
        category.setCategoryName(name);
        category.setParentId(parentId);
        category.setSortOrder(sort);
        category.setStatus(1);
        return category;
    }

    private void initSampleCourses() {
        long count = courseService.count();
        if (count > 0) {
            log.info("课程已存在，跳过创建");
            return;
        }

        User admin = userService.getByUsername("admin");
        if (admin == null) return;

        Course course1 = new Course();
        course1.setCourseName("Java 基础入门教程");
        course1.setDescription("本课程适合零基础学员，从Java语法基础开始，循序渐进地学习Java编程语言。课程内容包括：Java环境搭建、数据类型、运算符、流程控制、数组、面向对象编程、异常处理、集合框架等核心知识点。");
        course1.setDuration(120);
        course1.setViewCount(0);
        course1.setSortOrder(1);
        course1.setStatus(1);
        course1.setCreateUserId(admin.getId());
        course1.setCoverImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Java%20programming%20course%20cover%20with%20coffee%20cup%20and%20code%20syntax%20highlight&image_size=landscape_4_3");

        Course course2 = new Course();
        course2.setCourseName("Spring Boot 3 实战开发");
        course2.setDescription("深入学习Spring Boot 3框架，掌握企业级Java应用开发技能。内容涵盖：自动配置原理、Starter组件、数据访问集成、RESTful API设计、安全控制、监控与部署等。");
        course2.setDuration(180);
        course2.setViewCount(0);
        course2.setSortOrder(2);
        course2.setStatus(1);
        course2.setCreateUserId(admin.getId());
        course2.setCoverImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Spring%20Boot%20enterprise%20application%20development%20course%20cover&image_size=landscape_4_3");

        Course course3 = new Course();
        course3.setCourseName("MySQL 数据库从入门到精通");
        course3.setDescription("全面学习MySQL数据库，包括SQL语法、索引优化、事务管理、存储过程、视图、触发器等高级特性，以及数据库设计原则和性能调优技巧。");
        course3.setDuration(150);
        course3.setViewCount(0);
        course3.setSortOrder(3);
        course3.setStatus(1);
        course3.setCreateUserId(admin.getId());
        course3.setCoverImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=MySQL%20database%20course%20cover%20with%20data%20tables%20and%20relationships&image_size=landscape_4_3");

        Course course4 = new Course();
        course4.setCourseName("Vue 3 + Element Plus 前端开发");
        course4.setDescription("学习Vue 3的Composition API、响应式原理、Vue Router路由管理、Pinia状态管理，并结合Element Plus UI组件库快速开发企业级前端应用。");
        course4.setDuration(160);
        course4.setViewCount(0);
        course4.setSortOrder(4);
        course4.setStatus(1);
        course4.setCreateUserId(admin.getId());
        course4.setCoverImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Vue%203%20frontend%20development%20course%20cover%20modern%20UI%20design&image_size=landscape_4_3");

        Course course5 = new Course();
        course5.setCourseName("信息安全与数据保护");
        course5.setDescription("企业信息安全教育课程，内容包括：密码安全、网络攻击防范、数据加密技术、安全合规要求、应急响应机制等。");
        course5.setDuration(90);
        course5.setViewCount(0);
        course5.setSortOrder(5);
        course5.setStatus(1);
        course5.setCreateUserId(admin.getId());
        course5.setCoverImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=Cyber%20security%20information%20protection%20course%20cover%20with%20shield%20icon&image_size=landscape_4_3");

        courseService.saveBatch(Arrays.asList(course1, course2, course3, course4, course5));
        log.info("创建示例课程完成");
    }

    private void initSampleQuestions() {
        long count = questionBankService.count();
        if (count > 0) {
            log.info("题目已存在，跳过创建");
            return;
        }

        User admin = userService.getByUsername("admin");
        if (admin == null) return;

        List<QuestionBank> questions = Arrays.asList(
                createQuestion("SINGLE", "Java中，以下哪个是基本数据类型？", 
                        "String", "int", "Integer", "Object", "B", 5.0, "EASY", admin.getId(),
                        "Java基本数据类型包括：byte, short, int, long, float, double, char, boolean。String和Integer都是引用类型。"),
                
                createQuestion("SINGLE", "Spring Boot的核心特性是什么？", 
                        "手动配置", "自动配置", "需要XML配置", "不支持注解", "B", 5.0, "EASY", admin.getId(),
                        "Spring Boot的核心特性是自动配置（Auto-configuration），它能根据项目依赖自动配置Spring应用。"),
                
                createQuestion("SINGLE", "MySQL中，用于删除表的SQL语句是？", 
                        "DELETE TABLE", "DROP TABLE", "REMOVE TABLE", "CLEAR TABLE", "B", 5.0, "EASY", admin.getId(),
                        "DROP TABLE语句用于删除数据库表，DELETE TABLE不是正确的语法，DELETE用于删除表中的数据。"),
                
                createQuestion("MULTIPLE", "以下哪些是Java的访问修饰符？（多选）", 
                        "public", "private", "static", "protected", "A,B,D", 10.0, "MEDIUM", admin.getId(),
                        "Java的访问修饰符包括：public（公开）、private（私有）、protected（受保护）、default（默认，不写）。static是修饰符但不是访问修饰符。"),
                
                createQuestion("MULTIPLE", "Vue 3的Composition API包含哪些核心函数？（多选）", 
                        "ref", "reactive", "computed", "watch", "A,B,C,D", 10.0, "MEDIUM", admin.getId(),
                        "Vue 3的Composition API核心函数包括：ref、reactive、computed、watch、watchEffect、onMounted等生命周期钩子。"),
                
                createQuestion("JUDGE", "Java中的接口可以包含构造方法。", 
                        null, null, null, null, "错", 3.0, "EASY", admin.getId(),
                        "Java接口不能包含构造方法，接口中只能定义常量、抽象方法、默认方法和静态方法。"),
                
                createQuestion("JUDGE", "Spring Boot应用默认使用内嵌的Tomcat服务器。", 
                        null, null, null, null, "对", 3.0, "EASY", admin.getId(),
                        "Spring Boot默认使用内嵌的Tomcat作为Web服务器，也可以通过配置切换为Jetty或Undertow。"),
                
                createQuestion("JUDGE", "MySQL中，主键可以包含NULL值。", 
                        null, null, null, null, "错", 3.0, "EASY", admin.getId(),
                        "主键（PRIMARY KEY）约束要求列值唯一且不允许NULL值。唯一键（UNIQUE）可以允许一个NULL值。"),
                
                createQuestion("SINGLE", "在Java中，以下哪个关键字用于抛出异常？", 
                        "try", "catch", "throw", "finally", "C", 5.0, "MEDIUM", admin.getId(),
                        "throw关键字用于手动抛出异常对象。try用于包裹可能发生异常的代码，catch用于捕获异常，finally用于执行必须执行的代码。"),
                
                createQuestion("SINGLE", "MyBatis-Plus中，用于条件构造的核心类是？", 
                        "QueryWrapper", "SqlBuilder", "Criteria", "Example", "A", 5.0, "MEDIUM", admin.getId(),
                        "MyBatis-Plus使用QueryWrapper（或LambdaQueryWrapper）作为条件构造器，用于构建复杂的查询条件。")
        );

        questionBankService.saveBatch(questions);
        log.info("创建示例题目完成，共 {} 道题", questions.size());
    }

    private QuestionBank createQuestion(String type, String content, 
            String optionA, String optionB, String optionC, String optionD,
            String correctAnswer, double score, String difficulty, Long userId,
            String analysis) {
        QuestionBank question = new QuestionBank();
        question.setQuestionType(type);
        question.setContent(content);
        question.setOptionA(optionA);
        question.setOptionB(optionB);
        question.setOptionC(optionC);
        question.setOptionD(optionD);
        question.setCorrectAnswer(correctAnswer);
        question.setScore(BigDecimal.valueOf(score));
        question.setDifficulty(difficulty);
        question.setStatus(1);
        question.setCreateUserId(userId);
        question.setAnalysis(analysis);
        return question;
    }

    private void initSampleExamPaper() {
        long count = examPaperService.count();
        if (count > 0) {
            log.info("试卷已存在，跳过创建");
            return;
        }

        User admin = userService.getByUsername("admin");
        if (admin == null) return;

        ExamPaper paper = new ExamPaper();
        paper.setPaperName("Java 基础知识测试");
        paper.setDescription("测试Java基础编程知识，包括数据类型、面向对象、异常处理、集合框架等内容。");
        paper.setTotalScore(BigDecimal.valueOf(54.0));
        paper.setPassScore(BigDecimal.valueOf(32.0));
        paper.setDuration(60);
        paper.setQuestionCount(10);
        paper.setStatus(1);
        paper.setCreateUserId(admin.getId());
        
        examPaperService.save(paper);
        log.info("创建示例试卷完成");
    }
}
