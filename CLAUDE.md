# shop-demo Java 编码规范

## 项目约定

- JDK 17，Spring Boot 3.2，MyBatis-Plus 3.5
- 包名统一: `com.shop.demo`
- 数据库表名以 `t_` 前缀，字段名 snake_case
- Java 类字段 camelCase，自动映射

## 编码规范

### 命名规范
- 类名: PascalCase (如 `ProductService`)
- 方法名/变量名: camelCase (如 `findById`)
- 常量: UPPER_SNAKE_CASE (如 `ORDER_STATUS_PAID`)
- 包名: 全小写 (如 `com.shop.demo.service`)
- Entity 类名不加前缀/后缀，直接对应业务 (如 `User`, `Product`)
- DTO 以 `DTO` 结尾 (如 `UserLoginDTO`)
- VO 以 `VO` 结尾 (如 `UserVO`)

### Entity 规范
```java
@Data
@TableName("t_user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    // ... 其他字段
    @TableLogic
    private Integer deleted;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
```

### Controller 规范
- 类注解: `@RestController` + `@RequestMapping`
- 方法统一返回 `Result<T>`
- 使用 `@Valid` 做参数校验
- 不包含业务逻辑，仅调用 Service
```java
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Tag(name = "用户接口")
public class UserController {
    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<String> login(@RequestBody @Valid UserLoginDTO dto) {
        return Result.success(userService.login(dto));
    }
}
```

### Service 规范
- 接口定义在 `service/` 下，实现在 `service/impl/` 下
- 实现类加 `@Service`
- 继承 MyBatis-Plus `IService` / `ServiceImpl`
- 业务异常使用 `throw new BusinessException(code, message)`
```java
public interface UserService extends IService<User> {
    String login(UserLoginDTO dto);
}

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Override
    public String login(UserLoginDTO dto) {
        // 业务逻辑
    }
}
```

### Mapper 规范
- 继承 `BaseMapper<T>`
- 加 `@Mapper` 注解
```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
```

### DTO/VO 规范
- DTO 用于接收请求参数，加 validation 注解
- VO 用于封装响应数据，不暴露敏感字段
```java
@Data
public class UserLoginDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
}
```

### 统一响应体
```java
Result.success(data)     // 成功
Result.success()         // 成功(无数据)
Result.fail(message)     // 失败
Result.fail(code, message) // 失败(自定义code)
```

### 异常处理
- 业务异常: `throw new BusinessException("错误信息")`
- 全局捕获: `@RestControllerAdvice` + `@ExceptionHandler`
- 不要在 Controller 中 try-catch

### 其他约定
- 使用 `@RequiredArgsConstructor` 代替 `@Autowired`
- 时间类型统一用 `LocalDateTime`
- 金额类型统一用 `BigDecimal`
- 分页使用 MyBatis-Plus `Page<T>`
- 逻辑删除字段: `deleted` (0正常 1删除)
- 自动填充: `createTime` / `updateTime`
- 密码加密: BCrypt
- 认证: JWT Token 放在 Header `Authorization: Bearer <token>`
