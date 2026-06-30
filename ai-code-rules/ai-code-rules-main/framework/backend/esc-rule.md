# ESC接口

## （一）请求接口和返回接口

1.ESC请求接口和返回接口均包含公共报文头和业务报文两大部分，其中请求接口和返回接口的公共报文头一致，公共报文头包含SYS\_HEAD和APP\_HEAD两部分。
2.【强制】请求接口类和返回接口类每个项目只生成一次，所在模块为common-module，类路径为src/main/java/{基础包路径}/common/model/dto/esc，如果没有该类路径，需要自动生成，package包路径为{基础包路径}.common.model.dto.esc。

ESC请求接口代码示例：

```java
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * esc通用请求包装体
 * 统一接口请求格式：系统请求头 + 应用请求头 + 泛型业务请求体
 *
 * @param <T> 业务请求体泛型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Req<T> {

    @JsonProperty("SYS_HEAD")
    private SysHead sysHead;

    @JsonProperty("APP_HEAD")
    private AppHead appHead;

    @JsonProperty("BODY")
    private T body;

}
```

ESC返回接口代码示例：

```java
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * esc通用响应包装体
 * 统一接口返回格式：系统响应头 + 应用响应头 + 泛型业务响应体
 *
 * @param <T> 业务响应体泛型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Resp<T> {

    @JsonProperty("SYS_HEAD")
    private SysHead sysHead;

    @JsonProperty("APP_HEAD")
    private AppHead appHead;

    @JsonProperty("BODY")
    private T body;

}
```

## （二）公共报文头

### 1.公共报文头说明

公共报文头包含sys\_head和app\_head两部分。\
公共报文头：

| 英文名称        | 中文名称      | 数据类型/长度    | 约束条件      | 是否必输 | 备注                                                                                   |
| ----------- | --------- | ---------- | --------- | ---- | ------------------------------------------------------------------------------------ |
| PkgLength   | 报文长度      | String(8)  | sys\_head | 否    | 填写报文总长度，总长度不含PkgLength本身的长度。右对齐（定长报文：空位左补“零（0）”，如00001111）。以WebSevice形式调用时此字段不填写。    |
| ReqSeq      | 请求系统流水号   | String(22) | sys\_head | 是    | 服务消费方生成的通讯流水号，由服务消费的发起方生成，在同一系统内、交易日内保证唯一。                                           |
| ServiceID   | 服务代码      | String(11) | sys\_head | 是    | 服务唯一标识。由ESB服务清单提供；                                                                   |
| ChannelID   | 发起方渠道标识   | String(7)  | sys\_head | 是    | 交易功能的初始发起方渠道标识，通过渠道门户层系统接入时填写发送给服务提供方，中间系统保存，并向后端系统传递。                               |
| LegOrgID    | 发起方法人机构编码 | String(12) | sys\_head | 是    | 交易归属的法人机构编码，由总行统一分配；默认填写：9999，左对齐，不补空格或“零0”                                          |
| ReqDate     | 请求系统日期    | String(8)  | sys\_head | 是    | 请求系统发起的机器日期；格式：yyyyMMdd，如：20150101                                                   |
| ReqTime     | 请求系统时间    | String(6)  | sys\_head | 是    | 请求系统的交易发起时间；格式：hhmmss，如：230101                                                       |
| MAC         | MAC校验值    | String(16) | sys\_head | 否    | 请求时服务消费方生成MAC校验值，回应时ESB系统生成MAC校验值。MAC值的计算方式是：报文头结构不包含PkgLength和MAC值的MD5值             |
| Version     | 服务版本号     | String(6)  | sys\_head | 否    | MM.mmm，MM为大版本号，mm为小版本号，如：01.000；指定调用ESB发布服务的某个版本，由ESB服务清单提供；                         |
| Priority    | 运行优先级     | String(2)  | sys\_head | 否    | 作为交易调度优先级处理的依据，默认为00；                                                                |
| ReqSysID    | 请求系统编码    | String(3)  | sys\_head | 是    | 请求系统的系统编码                                                                            |
| DomainRef   | 请求者域名地址   | String(32) | sys\_head | 是    | 请求系统参考域名或者IP地址                                                                       |
| AcceptLang  | 接受语言      | String(7)  | sys\_head | 是    | 服务消费者接受的语言。取值根据ISO-639-1标准，默认为： “zh\_CN”，代表简体中文。                                     |
| GlobalSeq   | 全局流水号     | String(24) | sys\_head | 是    | 全局流水号；渠道层系统客户或柜员发起交易的最原始流水号，报文所经过的业务系统从服务消费方报文头中获取，在整个交易流转中保持不变（更多说明参见本文档3.3全局流水号）   |
| OrgSysID    | 发起方系统编码   | String(3)  | sys\_head | 是    | 渠道层系统客户或柜员发起交易的最原始系统编码，报文所经过的业务系统从服务消费方报文头中获取，在整个交易流转中保持不变。非渠道层系统自主发起的交易请求填写本系统系统编码。 |
| RespSeq     | 应答系统流水号   | String(22) | sys\_head | 否    | 服务提供方返回的系统流水号，如涉及组合服务则成功应答返回给渠道时，由IPP填写业务主体的系统应答流水号。                                 |
| RespDate    | 应答系统日期    | String(8)  | sys\_head | 否    | 服务提供方的系统日期 YYYYMMDD，如涉及组合服务则成功应答返回给渠道时，由IPP填写业务主体的系统日期；如：20150101                    |
| RespTime    | 应答系统时间    | String(6)  | sys\_head | 否    | 服务提供方的应答实践HHMMSS，如涉及组合服务则成功应答返回给渠道时，由IPP填写业务主体的系统时间；如：230101                         |
| TransStatus | 应答交易状态    | String(1)  | sys\_head | 否    | 取值：S – 调用成功 F – 调用失败                                                                 |
| RetCode     | 应答信息码     | String(10) | sys\_head | 否    | 服务提供方回应交易相关消息码                                                                       |
| RetMsg      | 应答信息码描述   | String(64) | sys\_head | 否    | 回应相关消息码的参考中文描述                                                                       |
| RespSysID   | 应答系统编码    | String(3)  | sys\_head | 否    | 服务提供方的系统编码，如涉及组合服务则成功应答返回给渠道时，由IPP填写业务主体的系统编码                                        |
| TrackCode   | 交易技术跟踪码   | String(10) | sys\_head | 否    | 服务提供方根据服务功能划分出的技术跟踪码，用于交易日志记录快速定位异常处理位置（暂未启用，留空）                                     |
| ReseFlg     | 预留标识      | String(1)  | sys\_head | 否    | 预留标识位                                                                                |
| ReseFld     | 预留字段      | String(23) | sys\_head | 否    | 预留字段                                                                                 |
| SvcScn      | 服务场景      | String(50) | sys\_head | 是    | 描述每个服务的应用场景，由ESB提供,具体在每个服务中说明.如果该服务只有一种使用场景默认值必须为：01                                 |
| TmlCd       | 终端号       | String(30) | sys\_head | 否    | 服务请求系统的终端标识号                                                                         |
| TlrNo       | 操作员       | String(30) | app\_head | 否    | app\_head                                                                            |
| BrId        | 机构代码      | String(30) | app\_head | 否    | app\_head                                                                            |

### 2.生成规则

1.根据约束列类型，生成两个接口类，类名分别为：SysHead.java和AppHead.java。\
2.【强制】SysHead.java和AppHead.java，为公共类，每个项目只生成一次，所在模块为common-module，类路径为src/main/java/{基础包路径}/common/model/dto/esc，如果没有该类路径，需要自动生成，package包路径为{基础包路径}.common.model.dto.esc。

SysHead.java示例

```java
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * esc通用系统请求/响应头
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SysHead {
    @JsonProperty("PkgLength")
    private String pkgLength;
    @JsonProperty("ReqSeq")
    private String reqSeq;
    @JsonProperty("ServiceID")
    private String serviceID;
    @JsonProperty("ChannelID")
    private String channelID;
    @JsonProperty("LegOrgID")
    private String legOrgID;
    @JsonProperty("ReqDate")
    private String reqDate;
    @JsonProperty("ReqTime")
    private String reqTime;
    @JsonProperty("MAC")
    private String mac;
    @JsonProperty("Version")
    private String version;
    @JsonProperty("Priority")
    private String priority;
    @JsonProperty("ReqSysID")
    private String reqSysID;
    @JsonProperty("DomainRef")
    private String domainRef;
    @JsonProperty("AcceptLang")
    private String acceptLang;
    @JsonProperty("GlobalSeq")
    private String globalSeq;
    @JsonProperty("OrgSysID")
    private String orgSysID;
    @JsonProperty("RespSeq")
    private String respSeq;
    @JsonProperty("RespDate")
    private String respDate;
    @JsonProperty("RespTime")
    private String respTime;
    @JsonProperty("TransStatus")
    private String transStatus;
    @JsonProperty("RetCode")
    private String retCode;
    @JsonProperty("RetMsg")
    private String retMsg;
    @JsonProperty("RespSysID")
    private String respSysID;
    @JsonProperty("TrackCode")
    private String trackCode;
    @JsonProperty("ReseFlg")
    private String reseFlg;
    @JsonProperty("ReseFld")
    private String reseFld;
    @JsonProperty("SvcScn")
    private String svcScn;
    @JsonProperty("TmlCd")
    private String tmlCd;
}
```

AppHead.java示例

```java
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * esc通用应用请求/响应头
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AppHead {
    @JsonProperty("TlrNo")
    private String tlrNo;

    @JsonProperty("BrId")
    private String brId;
}
```

## （三）业务报文生成规则

1.【强制】输入接口类名命名规则必须为：`{ESC接口信息英文名称}Request.java`，输出接口类名命名规则必须为：`{ESC接口信息英文名称}Response.java`\
【正例】ESC接口信息英文名称为CourseSend，那么输入接口类名为CourseSendRequest.java，输出接口类名为CourseSendResponse.java\
【反例】ESC接口信息英文名称为CourseSend，接口类名为CourseSendReq，或不使用接口英文名称\
2.【强制】类注释必须包括ESC接口信息的服务名称和场景名称\
3.【强制】接口类的字段的英文名必须为转为驼峰式的输入接口和输出接口中的英文名称\
【正例】接口英文名为teacherId，类的字段的英文名为teacherId；接口英文名为TeacherId，类的字段的英文名为teacherId\
【反例】接口英文名为teacherId，类的字段的英文名为teacher或id\
4.【强制】接口类字段的英文名与输入/输出接口文档中的英文名称不一致时，必须在字段上添加 @JsonProperty注解，注解内的JSON字段名必须与接口文档中的英文名称完全一致，不得修改，注解格式固定为：@JsonProperty("接口文档中的英文名称")。接口类字段的英文名与输入/输出接口文档中的英文名称完全一致时，禁止添加@JsonProperty注解。\
【正例】类的字段的英文名teacherId，接口英文名teacherId，名称一致不需要加注解@JsonProperty；类的字段的英文名为teacherId，接口英文名为TeacherId，名称不一致需要使用注解@JsonProperty("TeacherId")\
【反例】类的字段的英文名teacherId，接口英文名teacherId，使用了注解@JsonProperty；类的字段的英文名teacherId，接口英文名为TeacherId，注解为@JsonProperty("teacherId")或不使用注解\
5.【强制】接口类的字段的中文名必须为输入接口和输出接口中的中文名称\
【正例】接口中文名为课程ID，类的字段的中文名为课程ID\
【反例】接口中文名为课程ID，类的字段的中文名为课程或不使用接口中文名\
6.【强制】接口类的字段的类型必须为输入接口和输出接口中的数据类型\
【正例】接口字段类型为string，类的字段的类型也为string\
【反例】接口字段类型为string，类的字段的类型为int，或未说明参数类型，或使用模糊的“数字”、“文本”等描述\
7.【强制】所有接口类的字段类型前禁止显示完整的包路径(如java.util.List)，必须在类外使用import导入。\
8.【强制】根据接口字段的是否必输，在接口类的字段的中文名后标注“必填”或“非必填”属性\
【正例】接口字段中是否必输为Y，类的字段的中文名后标注（必填），即课程ID（必填）;接口字段中是否必输为N，类的字段的中文名后标注（非必填），即课程ID（非必填）\
【反例】接口字段中是否必输为Y，类的字段的中文名为课程ID或课程ID（非必填）;接口字段中是否必输为N，类的字段的中文名为课程ID（必填）\
9.【强制】如果备注不为空且不为start且不为end，在接口类的字段的中文名后拼接说明\
【正例】接口字段中文名为课程ID，注释说明为课程编号，则类的字段的中文名为“课程ID（必填），课程编号”\
【反例】接口字段中文名为课程ID，注释说明为课程编号，则类的字段的中文名为“课程ID（必填）”或“课程编号”\
10.【强制】如果接口字段备注为start或end，且数据类型为struct，那么字段英文名称相同的两个字段为一个新的接口类，必须将英文名称首字母大写，必须使用`{ESC接口信息英文名称+首字母大写的字段英文名称}`作为新的接口类的类名，且新的类作为ESC输入输出接口的一个字段。这两个英文名称相同的两个字段之间的字段为新的接口类的字段，规则与ESC接口生成规则一致，并且这部分字段不作为ESC输入输出接口中的字段。如果存在多组struct，则必须每组struct各生成一个类。\
11.【强制】如果接口字段备注为start或end，且数据类型为array，那么字段英文名称相同的两个字段为一个新的接口类，必须将英文名称首字母大写，必须使用`{ESC接口信息英文名称+首字母大写的字段英文名称}`作为新的接口类的类名，且新的类作为ESC输入输出接口的一个字段或数据类型为struct的类的一个字段，该字段类型为List<`{新的类的类名}`>。这两个英文名称相同的两个字段之间的字段为新的接口类的字段，规则与ESC接口生成规则一致，并且这部分字段不作为ESC输入输出接口中的字段。如果存在多组array，则必须每组array各生成一个类。\
12.【强制】接口必须使用注解@Data和@JsonInclude(JsonInclude.Include.NON\_NULL)。\
13.【强制】接口所在模块必须是：ESC接口信息的微服务名称。接口类路径必须放在：src/main/java/{基础包路径}/model/dto/esc路径下，如果没有该类路径，需要自动生成，package包路径为{基础包路径}.model.dto.esc。\
14.【强制】所有类必须独立成.java文件，禁止嵌套类、内部类、静态内部类，一个文件只允许一个public类。

## （四）通用EscManager生成规则

1.【强制】使用泛型设计的通用EscManager，不再需要为每个ESC接口创建xxxEscMapper实现类\
2.【强制】EscManager提供泛型方法：`<T, R> R callEsc(T request, Class<R> responseType, String serviceId, String sceneId, String url, String identifier)`\
3.【强制】EscManager依赖EscUtils，由EscUtils负责请求报文构建和REST请求发送\
4.【强制】所在模块：common-module。类路径：src/main/java/{基础包路径}/common/manager文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.manager。manager目录与util目录同级\
5.【强制】该类在一个工程项目中只生成一次，如果该类已存在，则不再重复生成\
6.【强制】禁止使用全包名类路径，所有类必须用 import 导入，使用处只写类名

通用EscManager示例：

```java
import com.njcb.common.util.EscUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 通用ESC服务调用Manager
 * 使用泛型设计，支持任意请求/响应对象类型
 */
@Component
public class EscManager {

    @Autowired
    private EscUtils escUtils;

    /**
     * 泛型方法：调用ESC接口
     * 通过EscUtils构建请求报文并发送REST请求
     *
     * @param request 请求参数对象
     * @param responseType 响应类型
     * @param serviceId 服务代码（11位）
     * @param sceneId 场景ID（原子服务ID）
     * @param url ESC服务URL
     * @param identifier 12位系统唯一标识
     * @param <T> 请求对象类型
     * @param <R> 响应对象类型
     * @return 响应结果
     */
    public <T, R> R callEsc(T request, Class<R> responseType, String serviceId, 
                           String sceneId, String url, String identifier) {
        return escUtils.callEscService(request, responseType, serviceId, sceneId, url, identifier);
    }
}
```

## （五）工具类

### 1. EscUtils生成规则

1.EscUtils用于调用ESC接口查询，负责请求报文构建和REST请求封装，支持外网模拟模式。\
2.【强制】所在模块：common-module。类路径：src/main/java/{基础包路径}/common/util文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.util。\
3.【强制】该类在一个工程项目中只生成一次，如果该类已存在，则不再重复生成。\
4.【强制】使用MapStruct实现对象到Map的高性能转换\
5.【强制】使用RestTemplate封装REST请求发送\
6.【强制】支持模拟模式：当配置`esc.mock.enabled=true`时，不调用真实RestTemplate，直接返回模拟数据\
7.【强制】禁止使用全包名类路径，所有类必须用 import 导入，使用处只写类名

```java
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.njcb.common.model.dto.esc.AppHead;
import com.njcb.common.model.dto.esc.Req;
import com.njcb.common.model.dto.esc.Resp;
import com.njcb.common.model.dto.esc.SysHead;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * ESC服务调用工具类
 * 提供统一的ESC数据查询、请求报文构建、REST请求发送、结果封装能力
 * 支持外网模拟模式，配置esc.mock.enabled=true启用
 */
@Component
public class EscUtils {

    @Autowired(required = false)
    private RestTemplate restTemplate;

    @Value("${esc.mock.enabled:false}")
    private boolean mockEnabled;

    private static final Logger logger = LogManager.getLogger(EscUtils.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用ESC服务（泛型方法）
     * 根据配置决定调用真实ESC服务或返回模拟数据
     *
     * @param request 请求参数对象
     * @param responseType 响应类型
     * @param serviceId 服务代码
     * @param sceneId 场景ID
     * @param url ESC服务URL
     * @param identifier 12位系统唯一标识
     * @param <T> 请求对象类型
     * @param <R> 响应对象类型
     * @return 响应结果
     */
    public <T, R> R callEscService(T request, Class<R> responseType, String serviceId,
                                   String sceneId, String url, String identifier) {
        // 模拟模式：直接返回静态模拟数据
        if (mockEnabled) {
            logger.info("ESC模拟模式已启用，返回模拟数据, serviceId: {}, sceneId: {}", serviceId, sceneId);
            return generateMockData(responseType, serviceId);
        }

        try {
            // 1. 构建请求报文
            Req<T> req = buildRequest(request, serviceId, sceneId, identifier);
            
            // 2. 序列化为JSON
            String reqStr = objectMapper.writeValueAsString(req);
            logger.info("EscUtils 请求参数: {}", reqStr);

            // 3. 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(reqStr, headers);

            // 4. 发送POST请求
            String responseStr = restTemplate.postForObject(url, requestEntity, String.class);
            logger.info("EscUtils 响应结果: {}", responseStr);

            // 5. 解析响应
            if (responseStr != null) {
                Resp<R> resp = objectMapper.readValue(responseStr, 
                    objectMapper.getTypeFactory().constructParametricType(Resp.class, responseType));
                return resp.getBody();
            }
        } catch (Exception e) {
            logger.error("EscUtils 调用ESC服务失败, serviceId: {}, sceneId: {}", serviceId, sceneId, e);
        }

        return null;
    }

    /**
     * 构建ESC请求报文
     */
    private <T> Req<T> buildRequest(T body, String serviceId, String sceneId, String identifier) {
        Req<T> req = new Req<>();
        
        // 构建系统请求头
        SysHead sysHead = new SysHead();
        sysHead.setReqSeq(UUID.randomUUID().toString().replace("-", "").substring(0, 22));
        sysHead.setServiceID(serviceId);
        sysHead.setChannelID("0000001");
        sysHead.setLegOrgID("9999");
        sysHead.setReqDate(new SimpleDateFormat("yyyyMMdd").format(new Date()));
        sysHead.setReqTime(new SimpleDateFormat("HHmmss").format(new Date()));
        sysHead.setReqSysID("RCP");
        sysHead.setDomainRef("localhost");
        sysHead.setAcceptLang("zh_CN");
        sysHead.setGlobalSeq(UUID.randomUUID().toString().replace("-", "").substring(0, 24));
        sysHead.setOrgSysID("RCP");
        sysHead.setSvcScn(sceneId);
        req.setSysHead(sysHead);

        // 构建应用请求头
        AppHead appHead = new AppHead();
        appHead.setTlrNo(identifier);
        req.setAppHead(appHead);

        // 设置业务体
        req.setBody(body);

        return req;
    }

    /**
     * 生成模拟数据（外网开发环境使用）
     */
    @SuppressWarnings("unchecked")
    private <R> R generateMockData(Class<R> responseType, String serviceId) {
        try {
            R response = responseType.getDeclaredConstructor().newInstance();
            return response;
        } catch (Exception e) {
            logger.error("EscUtils 生成模拟数据失败, serviceId: {}", serviceId, e);
            return null;
        }
    }
}
```

### 2. RestTemplate配置类生成规则

1.RestTemplateConfig用于配置RestTemplate Bean，支持连接池和超时设置。\
2.【强制】所在模块：common-module。类路径：src/main/java/{基础包路径}/common/config文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.config。\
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
                .connectTimeout(Duration.ofSeconds(30))
                .readTimeout(Duration.ofSeconds(60))
                .build();
    }
}
```

## （六）业务Service调用示例

业务Service中注入EscManager并调用泛型方法：

```java
import com.njcb.common.manager.EscManager;
import com.njcb.customer.model.dto.esc.CourseSendRequest;
import com.njcb.customer.model.dto.esc.CourseSendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 课程推送服务
 */
@Slf4j
@Service
public class CourseSendService {

    @Autowired
    private EscManager escManager;

    @Value("${esc.base-url:http://esc-service:8080}")
    private String escBaseUrl;

    /**
     * 推送课程信息
     *
     * @param request 请求参数
     * @return 响应结果
     */
    public CourseSendResponse sendCourse(CourseSendRequest request) {
        String serviceId = "10011000010";  // 服务代码
        String sceneId = "25";              // 场景ID
        String url = escBaseUrl + "/esc/courseSend";
        String identifier = "TEST000001";   // 12位系统唯一标识

        // 调用通用EscManager的泛型方法
        return escManager.callEsc(request, CourseSendResponse.class, serviceId, sceneId, url, identifier);
    }
}
```

## （七）数据模拟（仅在外网使用）

### 1. EscUtils模拟数据规则

1.【强制】模拟数据逻辑统一在 `EscUtils.generateMockData()` 方法中处理，不单独创建 MockEscManager。\
2.【强制】当配置 `esc.mock.enabled=true` 时，`EscUtils.callEscService()` 自动返回模拟数据，无需修改业务代码。\
3.【强制】根据ESC接口信息的服务代码和返回参数，在 `generateMockData()` 方法中添加对应的 if 分支。

## （八）服务编号枚举类

1.【强制】枚举类在一个项目仅生成一次，如果该类已存在，则在现有枚举中新增枚举项，不重复生成类。\
2.【强制】所在模块：common-module。类路径：src/main/java/{基础包路径}/common/enums文件夹下，如果没有该路径，需要自动生成，package包路径：{基础包路径}.common.enums。\
3.【强制】枚举命名规则：`EscServiceIdEnum`\
4.【强制】枚举项包含三个属性：`serviceId`（服务代码）、`sceneId`（场景ID）、`serviceName`（服务名称）\
5.【强制】枚举项注释为ESC接口信息的服务名称

```java
/**
 * ESC Service ID Enum
 * Centralized management of all ESC service codes and scene IDs to avoid hardcoding
 */
public enum EscServiceIdEnum {

    /**
     * Course Send Service
     */
    COURSE_SEND("10011000010", "25", "COURSE_SEND"),

    /**
     * Customer Query Service
     */
    CUSTOMER_QUERY("10011000020", "01", "CUSTOMER_QUERY");

    /**
     * Service Code (11 digits)
     */
    private final String serviceId;

    /**
     * Scene ID (Atomic Service ID)
     */
    private final String sceneId;

    /**
     * Service Name (English)
     */
    private final String serviceName;

    EscServiceIdEnum(String serviceId, String sceneId, String serviceName) {
        this.serviceId = serviceId;
        this.sceneId = sceneId;
        this.serviceName = serviceName;
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getSceneId() {
        return sceneId;
    }

    public String getServiceName() {
        return serviceName;
    }
}
```

### EscServiceIdEnum使用示例

```java
import com.njcb.common.constant.EscServiceIdEnum;
import com.njcb.common.manager.EscManager;

@Service
public class CourseSendService {

    @Autowired
    private EscManager escManager;

    public CourseSendResponse sendCourse(CourseSendRequest request) {
        // 使用枚举替代硬编码字符串
        EscServiceIdEnum serviceEnum = EscServiceIdEnum.COURSE_SEND;
        
        return escManager.callEsc(
            request, 
            CourseSendResponse.class, 
            serviceEnum.getServiceId(),  // 服务代码
            serviceEnum.getSceneId(),    // 场景ID
            "http://esc-service:8080/esc/courseSend", 
            "TEST000001"
        );
    }
}
```

## （九）常量类

1.【强制】常量类在一个项目仅生成一次，如果该类已存在，则不再重复生成。\
2.【强制】所在模块：common-module。类路径：src/main/java/{基础包路径}/common/constant文件夹下，如果没有该类路径，需要自动生成，package包路径为{基础包路径}.common.constant。

```java
/**
 * ESC 服务常量类
 */
public final class EscConstant {

    private EscConstant() {}

    /**
     * 系统编号
     */
    public static final String SYS_NO = "RCP";

}
```

## （九）配置文件

在application.yml中添加ESC配置：

```yaml
esc:
  base-url: http://esc-service:8080
  mock:
    enabled: false
```

## （十）提示词

1.读取需求文档中所有标有“ESC接口”的ESC信息。\
2.根据需求文档中的“ESC接口信息”和“输入/输出接口”，生成请求接口类（xxxRequest.java）和返回接口类（xxxResponse.java）\
3.生成通用EscManager，不再需要为每个接口生成xxxEscMapper\
4.生成EscUtils工具类，负责请求报文构建和REST请求封装，包含模拟数据逻辑\
5.生成SysHead、AppHead、Req、Resp等基础组件\
6.生成EscServiceIdEnum枚举类，将所有ESC接口信息的服务代码、场景ID和服务名称作为枚举项添加到枚举类中
7.根据需求文档中的“ESC接口信息”和“返回参数”，在EscUtils.generateMockData()方法中添加对应的模拟数据if分支

### 参考文档

遵循规则:参见本markdown文件的ESC接口\
需求文档路径:`.Specs/${模块名}/ESC接口/${spec文件名}.md`
