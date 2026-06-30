# Daas接口

## （一） 接口规则

### 1. 请求接口生成规则

1.【强制】请求接口类名命名规则：`${Daas接口信息的接口英文名}Request.java`\
【正例】Daas接口信息的接口英文名为EmployeeQuery，那么请求接口类名为EmployeeQueryRequest.java\
【反例】Daas接口信息的接口英文名为EmployeeQuery，请求接口类名为EmployeeQueryReq，或不使用接口英文名\
2.【强制】类注释包括Daas接口信息的服务编号和服务名称\
3.【强制】请求接口类的字段的英文名为转为驼峰式的请求参数的pms.开头的参数英文名\
【正例】参数英文名为pms.query\_date，类的字段的英文名为queryDate；参数英文名为pms.queryorg\_date，类的字段的英文名为queryOrgDate；参数英文名为pms.queryorg，类的字段的英文名为queryOrg\
【反例】参数英文名为pms.query\_date，类的字段的英文名为pmsQueryDate或querydate或query\_date或query\_Date\
4.【强制】接口类的字段的注释中文名为请求参数的参数中文名\
【正例】参数中文名为查询日期，类的字段的中文名为查询日期\
【反例】参数中文名为查询日期，类的字段的中文名为日期或查询或统计日期\
5.【强制】接口类的字段的类型为请求参数的参数类型\
【正例】参数类型为string，类的字段的类型也为string\
【反例】参数类型为string，类的字段的类型为int，或未说明参数类型，或使用模糊的“数字”、“文本”等描述\
6.【强制】根据请求参数的必填参数，在接口类的字段的中文名后标注“必填”或“非必填”属性\
【正例】请求参数中必填参数为true，类的中文名后标注（必填），即查询日期（必填）;参数的必填参数为false，类的中文名后标注（非必填），即查询日期（非必填）\
【反例】请求参数中必填参数为true，类的中文名为查询日期或查询日期（非必填）;参数的必填参数为false，类的中文名为查询日期或查询日期（必填）\
7.【强制】如果请求参数的字段的注释说明不为空且不为start且不为end，在接口类的中文名后拼接注释说明\
【正例】请求参数中参数中文名为查询日期，注释说明为查询的数据日期，则类的字段的中文名为“查询日期（必填），查询的数据日期”\
【反例】请求参数中参数中文名为查询日期，注释说明为查询的数据日期，则类的字段的中文名为“查询日期（必填）”或“查询的数据日期”\
8.【强制】如果接口字段注释说明为start或end，且参数类型为struct，那么字段参数英文名相同的两个字段为一个新的接口类，将参数英文名首字母大写，使用`{Daas接口信息接口英文名+首字母大写的字段参数英文名}`作为新的接口类的类名，且新的类作为Daas请求接口的一个字段。这两个参数英文名相同的两个字段之间的字段为新的接口类的字段，规则与Daas接口生成规则一致，并且这部分字段不作为Daas请求接口中的字段。如果存在多组struct，则每组struct各生成一个类。\
9.【强制】如果接口字段注释说明为start或end，且参数类型为List或List<object>，那么字段参数英文名相同的两个字段为一个新的接口类，将参数英文名首字母大写，使用`{Daas接口信息接口英文名+首字母大写的字段参数英文名}`作为新的接口类的类名，且新的类作为Daas请求接口的一个字段或参数类型为struct的类的一个字段，该字段类型为List<`{新的类的类名}`>。这两个参数英文名相同的两个字段之间的字段为新的接口类的字段，规则与Daas接口生成规则一致，并且这部分字段不作为Daas请求接口中的字段。如果存在多组List，则每组List各生成一个类。\
10.【强制】接口需要使用注解@Data\
11.【强制】在接口类的字段类型前不要显示完整的包路径(如java.util.List)，必须在类外使用import导入\
12.【强制】接口所在微服务：Daas接口信息的微服务名称。接口类路径：src/main/java/{基础包路径}/model/dto/daas路径下，如果没有该类路径，需要自动生成，package包路径：{基础包路径}.model.dto.daas\
13.【强制】所有类必须独立成.java文件，禁止嵌套类、内部类、静态内部类，一个文件只允许一个public类。

请求接口java代码示例：

```java
import lombok.Data;

/**
 * 服务编号：AOP_Emply_Info_Query
 * 服务名称：员工信息查询
 */
@Data
public class EmployeeQueryRequest {

    /**
     * 查询日期（必填），查询的数据日期
     */
    private String queryDate;

    /**
     * 员工号（必填）
     */
    private String emplyNo;

}
```

### 2. 通用DaasManager生成规则（替代原Mapper规则）

1.【强制】使用泛型设计的通用DaasManager，不再需要为每个Daas接口创建xxxDaasMapper实现类\
2.【强制】DaasManager提供泛型方法：`Map<String, Object> queryDaas(T queryObj, String serviceId, String seqNo, int limit, int start)`\
3.【强制】DaasManager依赖DaasUtils，由DaasUtils负责对象到Map的转换和REST请求发送\
4.【强制】所在模块：common-module。类路径：src/main/java/{基础包路径}/common/manager文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.manager。manager目录与util目录同级\
5.【强制】该类在一个工程项目中只生成一次，如果该类已存在，则不再重复生成\
6.【强制】禁止使用全包名类路径，所有类必须用 import 导入，使用处只写类名

通用DaasManager示例：

```java
import com.njcb.common.util.DaasUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 通用DAAS服务调用Manager
 * 使用泛型设计，支持任意请求对象类型
 */
@Component
public class DaasManager {

    @Autowired
    private DaasUtils daasUtils;

    /**
     * 泛型方法：从DaaS查询数据
     * 通过DaasUtils将查询对象转换为Map并发送REST请求
     *
     * @param queryObj 查询参数对象
     * @param serviceId 服务编号
     * @param seqNo 请求唯一标识
     * @param limit 分页每页记录数，最大限制为1000，默认20
     * @param start DaaS分页接口的页码，默认值1
     * @param <T> 查询对象类型
     * @return 包含retCode、retMsg、dataList、totalCount的Map结果
     */
    public <T> Map<String, Object> queryDaas(T queryObj, String serviceId, String seqNo, int limit, int start) {
        return daasUtils.queryDataFromDaas(queryObj, serviceId, seqNo, limit, start);
    }
}
```

## （二） 工具类

### 1. IdentityUtils生成规则

1.IdentityUtils用于生成请求参数的identity身份标识，代码如下。\
2.【强制】所在微服务：common-module。类路径：src/main/java/{基础包路径}/common/util文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.util。\
3.【强制】该类在一个工程项目中只生成一次，如果该类已存在，则不再重复生成。\
4.【强制】禁止使用全包名类路径，所有类必须用 import 导入，使用处只写类名

```java
import com.njcb.common.constant.DaasConstant;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

/**
 * Daas请求身份标识identity生成工具类
 * 用于根据指定规则生成Base64编码的identity标识
 * 拼接规则：userId||orgId||sysno||时间戳(毫秒) → Base64编码
 */
public class IdentityUtils {

    /**
     * 生成Base64编码的identity身份标识
     *
     * @return Base64编码后的identity字符串
     */
    public static String generateIdentity() {
        String userId = "1010101";
        String orgId = "001";
        String sysno = DaasConstant.SYS_NO;
        long time = new Date().getTime();

        String identityStr = String.join("||", userId, orgId, sysno, String.valueOf(time));
        byte[] encodedBytes = Base64.getEncoder().encode(identityStr.getBytes(StandardCharsets.UTF_8));
        return new String(encodedBytes, StandardCharsets.UTF_8);
    }
}
```

### 2. DaasUtils生成规则

1.DaasUtils用于调用Daas接口查询，负责对象到Map的转换和REST请求封装，支持外网模拟模式。\
2.【强制】所在微服务：common-module。类路径：src/main/java/{基础包路径}/common/util文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.util。\
3.【强制】该类在一个工程项目中只生成一次，如果该类已存在，则不再重复生成。\
4.【强制】使用ObjectMapper实现对象到Map的通用转换\
5.【强制】支持模拟模式：当配置`daas.mock.enabled=true`时，不调用真实RestTemplate，直接返回模拟数据\
6.【强制】禁止使用全包名类路径，所有类必须用 import 导入，使用处只写类名

```java
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.njcb.common.constant.DaasConstant;
import com.njcb.common.model.dto.daas.DaasRequestDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DAAS服务调用工具类
 * 提供统一的DAAS数据查询、对象转换、REST请求发送、结果封装能力
 * 支持外网模拟模式，配置daas.mock.enabled=true启用
 */
@Component
public class DaasUtils {

    @Autowired(required = false)
    private RestTemplate restTemplate;

    @Value("${daas.base-url:http://daas-service:8080}")
    private String daasBaseUrl;

    @Value("${daas.mock.enabled:false}")
    private boolean mockEnabled;

    private static final Logger logger = LogManager.getLogger(DaasUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 从DaaS查询数据（泛型方法）
     * 根据配置决定调用真实Daas服务或返回模拟数据
     *
     * @param queryObj 查询参数对象
     * @param serviceId 服务编号
     * @param seqNo 请求唯一标识
     * @param limit 分页每页记录数
     * @param start 分页起始页码
     * @param <T> 查询对象类型
     * @return 包含retCode、retMsg、dataList、totalCount的Map结果
     */
    public <T> Map<String, Object> queryDataFromDaas(T queryObj, String serviceId, String seqNo, int limit, int start) {
        // 模拟模式：直接返回静态模拟数据，不调用真实RestTemplate
        if (mockEnabled) {
            logger.info("Daas模拟模式已启用，返回模拟数据, serviceId: {}", serviceId);
            return generateMockData(serviceId);
        }

        // 生产模式：调用真实Daas服务
        Map<String, Object> result = new HashMap<>();
        result.put("retCode", DaasConstant.RET_CODE_INIT);
        result.put("retMsg", DaasConstant.RET_MSG_INIT);
        result.put("dataList", new ArrayList<>());
        result.put("totalCount", 0);

        try {
            // 1. 使用ObjectMapper将对象转换为Map（通用转换）
            Map<String, Object> paramMap = objectMapper.convertValue(queryObj, new TypeReference<Map<String, Object>>() {});

            // 2. 构建公共属性Map
            Map<String, Object> propMap = new HashMap<>();
            propMap.put("seqNo", seqNo);
            propMap.put("identity", IdentityUtils.generateIdentity());
            propMap.put("limit", limit);
            propMap.put("start", start);

            // 3. 组装DAAS请求对象
            DaasRequestDto daasRequestDto = new DaasRequestDto();
            daasRequestDto.setServiceId(serviceId);
            daasRequestDto.setParamMap(paramMap);
            daasRequestDto.setPropMap(propMap);

            // 4. 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<DaasRequestDto> requestEntity = new HttpEntity<>(daasRequestDto, headers);

            // 5. 通过RestTemplate发送POST请求，使用TypeReference指定泛型类型
            String url = daasBaseUrl + "/daas/query";
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            // 6. 使用TypeReference解析响应，避免类型擦除问题
            Map<String, Object> daasResult = null;
            if (response.getBody() != null) {
                daasResult = objectMapper.readValue(response.getBody(), new TypeReference<Map<String, Object>>() {});
            }

            // 7. 处理返回结果
            if (daasResult != null && DaasConstant.RET_CODE_SUCCESS.equals(daasResult.get("retCode"))) {
                result.put("retCode", daasResult.get("retCode"));
                result.put("retMsg", daasResult.get("retMsg"));
                result.put("dataList", daasResult.get("dataList") == null ? new ArrayList<>() : daasResult.get("dataList"));
                result.put("totalCount", daasResult.get("totalCount") == null ? 0 : daasResult.get("totalCount"));
            } else {
                if (daasResult != null) {
                    result.put("retCode", daasResult.get("retCode"));
                    result.put("retMsg", daasResult.get("retMsg"));
                    logger.error("{} 调用 Daas 服务失败, retCode:{}, retMsg:{}", serviceId, daasResult.get("retCode"), daasResult.get("retMsg"));
                } else {
                    result.put("retCode", DaasConstant.RET_CODE_EMPTY);
                    result.put("retMsg", DaasConstant.RET_MSG_EMPTY);
                    logger.error("{} 调用 Daas 服务返回null", serviceId);
                }
            }
        } catch (Exception e) {
            logger.error("{} 调用 Daas 服务发生异常", serviceId, e);
            result.put("retCode", DaasConstant.RET_CODE_ERROR);
            result.put("retMsg", DaasConstant.RET_MSG_ERROR);
        }

        return result;
    }

    /**
     * 生成模拟数据（外网开发环境使用）
     * 根据服务编号返回对应的模拟数据
     *
     * @param serviceId 服务编号
     * @return 模拟的查询结果
     */
    private Map<String, Object> generateMockData(String serviceId) {
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("retCode", DaasConstant.RET_CODE_SUCCESS);
        mockResult.put("retMsg", DaasConstant.RET_MSG_SUCCESS);
        mockResult.put("dataList", new ArrayList<>());
        mockResult.put("totalCount", 0);

        // 根据服务编号返回对应的模拟数据
        if ("AOP_EMPLY_INFO_QUERY".equals(serviceId)) {
            List<Map<String, Object>> dataList = new ArrayList<>();
            Map<String, Object> employee = new HashMap<>();
            employee.put("etl_dt", "2026-03-24");
            employee.put("emply_no", "EMP20260001");
            employee.put("emply_name", "张三");
            employee.put("dept_name", "技术部");
            employee.put("position", "工程师");
            dataList.add(employee);

            Map<String, Object> employee2 = new HashMap<>();
            employee2.put("etl_dt", "2026-03-24");
            employee2.put("emply_no", "EMP20260002");
            employee2.put("emply_name", "李四");
            employee2.put("dept_name", "产品部");
            employee2.put("position", "产品经理");
            dataList.add(employee2);

            mockResult.put("dataList", dataList);
            mockResult.put("totalCount", dataList.size());
        }

        // 其他服务编号的模拟数据可以在这里添加
        // else if ("OTHER_SERVICE_ID".equals(serviceId)) { ... }

        return mockResult;
    }
}
```

### 3. RestTemplate配置类生成规则

1.RestTemplateConfig用于配置RestTemplate Bean，支持连接池和超时设置。\
2.【强制】所在微服务：common-module。类路径：src/main/java/{基础包路径}/common/config文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.config。\
3.【强制】该类在一个工程项目中只生成一次，如果该类已存在，则不再重复生成。

```java
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * RestTemplate配置类
 * 配置HTTP客户端连接池、超时等参数
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(30))
                .setReadTimeout(Duration.ofSeconds(60))
                .build();
    }
}
```

## （三） 数据传输对象

### 1. DaasRequestDto生成规则

1.DaasRequestDto为调用Daas的请求接口，用于封装请求参数。\
2.【强制】所在微服务：common-module。类路径：src/main/java/{基础包路径}/common/model/dto/daas文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.model.dto.daas。\
3.【强制】该类在一个工程项目中只生成一次，如果该类已存在，则不再重复生成。

```java
import lombok.Data;

import java.util.Map;

/**
 * Daas接口请求DTO
 * 用于封装Daas查询的请求参数
 */
@Data
public class DaasRequestDto {

    /**
     * 服务编号
     */
    private String serviceId;

    /**
     * 业务参数Map
     */
    private Map<String, Object> paramMap;

    /**
     * 公共属性Map（流水号、身份标识、分页参数）
     */
    private Map<String, Object> propMap;
}
```

## （四） 数据模拟（仅在外网使用）

### 1. DaasUtils模拟数据规则

1.【强制】模拟数据逻辑统一在 `DaasUtils.generateMockData()` 方法中处理，不单独创建 MockDaasManager。\
2.【强制】当配置 `daas.mock.enabled=true` 时，`DaasUtils.queryDataFromDaas()` 自动返回模拟数据，无需修改业务代码。\
3.【强制】根据Daas接口信息的服务编号和返回参数，在 `generateMockData()` 方法中添加对应的 if 分支。\
4.【强制】if/else if规则：\
4.1 注释为Daas接口信息的服务编号和服务名称；\
4.2 条件表达式equals的目标对象为Daas接口信息的服务编号；\
4.3 代码块的List列表里装的对象类型是Daas接口的返回参数，并根据返回参数修改模拟数据代码；\
4.4 其余部分代码不做任何改动。

### 2. 业务Service调用示例

业务Service中注入DaasManager并调用泛型方法：

```java
import com.njcb.common.manager.DaasManager;
import com.njcb.customer.model.dto.daas.EmployeeQueryRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 员工信息查询服务
 */
@Slf4j
@Service
public class EmployeeQueryService {

    @Autowired
    private DaasManager daasManager;

    /**
     * 查询员工信息
     *
     * @param request 查询请求
     * @return 查询结果
     */
    public Map<String, Object> queryEmployee(EmployeeQueryRequest request) {
        String seqNo = "SEQ" + System.currentTimeMillis();
        int limit = 10;
        int start = 1;

        // 直接调用通用DaasManager的泛型方法
        return daasManager.queryDaas(request, "AOP_EMPLY_INFO_QUERY", seqNo, limit, start);
    }
}
```

## （五） 常量类

1.【强制】常量类在一个项目仅生成一次，如果该类已存在，则不再重复生成。\
2.【强制】所在微服务：common-module。类路径：src/main/java/{基础包路径}/common/constant文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.constant。

```java
/**
 * DAAS 服务常量类
 */
public final class DaasConstant {

    private DaasConstant() {}

    public static final String SYS_NO = "RCP";

    public static final String RET_CODE_SUCCESS = "200";
    public static final String RET_MSG_SUCCESS = "调用执行成功";

    public static final String RET_CODE_INIT = "D0000";
    public static final String RET_MSG_INIT = "Daas系统异常";
    public static final String RET_CODE_EMPTY = "D0001";
    public static final String RET_MSG_EMPTY = "Daas系统返回null";
    public static final String RET_CODE_ERROR = "D0002";
    public static final String RET_MSG_ERROR = "调用DaaS服务发生异常";

}
```

## （六） 服务编号枚举类

1.【强制】枚举类在一个项目仅生成一次，如果该类已存在，则在现有枚举中新增枚举项，不重复生成类。\
2.【强制】所在微服务：common-module。类路径：src/main/java/{基础包路径}/common/enums文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.enums。
3.【强制】枚举命名规则：`DaasServiceIdEnum`
4.【强制】枚举项命名规则：服务编号的大写，下划线分隔，如 `RBM_A_ROA_INDV_CST_ASTIT_KEY_LINK`
5.【强制】枚举项包含两个属性：`serviceId`（服务编号）、`serviceName`（服务名称）
6.【强制】枚举项注释为Daas接口信息的服务名称

```java
/**
 * DAAS服务编号枚举
 * 集中管理所有DAAS服务编号，避免硬编码
 */
public enum DaasServiceIdEnum {

    /**
     * 员工信息查询
     */
    AOP_EMPLY_INFO_QUERY("AOP_EMPLY_INFO_QUERY", "员工信息查询"),

    /**
     * 个人客户资产类指标通用接口-关键链路
     */
    RBM_A_ROA_INDV_CST_ASTIT_KEY_LINK("RBM_A_ROA_INDV_CST_ASTIT_KEY_LINK", "个人客户资产类指标通用接口-关键链路"),

    /**
     * 个人客户负债类指标通用接口-关键链路
     */
    RBM_A_ROA_INDV_CST_DBTIT_KEY_LINK("RBM_A_ROA_INDV_CST_DBTIT_KEY_LINK", "个人客户负债类指标通用接口-关键链路");

    /**
     * 服务编号
     */
    private final String serviceId;

    /**
     * 服务名称
     */
    private final String serviceName;

    ServiceIdEnum(String serviceId, String serviceName) {
        this.serviceId = serviceId;
        this.serviceName = serviceName;
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }
}
```

### DaasServiceIdEnum使用示例

```java
import com.njcb.common.constant.ServiceIdEnum;
import com.njcb.common.manager.DaasManager;

@Service
public class MyService {

    @Autowired
    private DaasManager daasManager;

    public void queryData(MyRequest request) {
        // 使用枚举替代硬编码字符串
        Map<String, Object> result = daasManager.queryDaas(
            request,
            ServiceIdEnum.AOP_EMPLY_INFO_QUERY.getServiceId(),  // 使用枚举
            "SEQ" + System.currentTimeMillis(),
            10,
            1
        );
    }
}
```

## （七） 配置文件

在application.yml中添加Daas配置：

```yaml
daas:
  base-url: http://daas-service:8080
  mock:
    enabled: false
```

## （八） 提示词

1.读取需求文档中所有标有“Daas接口信息”和“请求参数”、"返回参数"的Daas信息
2.根据需求文档中的“Daas接口信息”和“请求参数”，生成请求接口类（xxxRequest.java）
3.生成通用DaasManager，不再需要为每个接口生成xxxDaasMapper
4.生成DaasUtils工具类，负责对象转换和REST请求封装，包含模拟数据逻辑
5.生成RestTemplateConfig、DaasRequestDto等基础组件
6.生成DaasServiceIdEnum枚举类，将所有Daas接口信息的服务编号和服务名称作为枚举项添加到枚举类中
7.根据需求文档中的“Daas接口信息”和“返回参数”，在DaasUtils.generateMockData()方法中添加对应的模拟数据if分支

### 参考文档

遵循规则:参见本markdown文件的Daas接口\
需求文档路径:`.Specs/${模块名}/Daas接口/${spec文件名}.md`
