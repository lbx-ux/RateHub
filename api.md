# 项目后端接口文档

# 用户管理


## 更新个人详细资料


**接口地址**:`/user/update`


**请求方式**:`PUT`


**请求数据类型**:`application/x-www-form-urlencoded,application/json`


**响应数据类型**:`*/*`


**接口描述**:<p>更新当前登录用户的昵称、头像、简介、城市、生日等信息</p>



**请求示例**:


```javascript
{
  "birthday": "2000-01-01",
  "introduce": "热爱美食与分享的探店达人",
  "city": "杭州",
  "gender": "0",
  "icon": "http://localhost:9000/ratehub/avatar/example.jpg",
  "nickName": "RateHub_user"
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userUpdateQO|修改个人资料参数|body|true|UserUpdateQO|UserUpdateQO|
|&emsp;&emsp;birthday|出生日期||false|string(date)||
|&emsp;&emsp;introduce|个人简介||false|string||
|&emsp;&emsp;city|所在城市||false|string||
|&emsp;&emsp;gender|性别（0: 男, 1: 女）||false|string||
|&emsp;&emsp;icon|头像图片地址||false|string||
|&emsp;&emsp;nickName|用户昵称||false|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 修改登录密码


**接口地址**:`/user/password`


**请求方式**:`PUT`


**请求数据类型**:`application/x-www-form-urlencoded,application/json`


**响应数据类型**:`*/*`


**接口描述**:<p>校验旧密码并更新为新密码</p>



**请求示例**:


```javascript
{
  "oldPassword": "123456",
  "newPassword": "654321"
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|passwordQO|修改密码请求参数|body|true|PasswordQO|PasswordQO|
|&emsp;&emsp;oldPassword|旧密码||true|string||
|&emsp;&emsp;newPassword|新密码（4-10位）||true|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 用户今日签到


**接口地址**:`/user/sign`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>基于 Redis BitMap 进行每日签到记录</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 退出登录


**接口地址**:`/user/logout`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>注销当前登录状态并从 Redis 中清除用户 Token</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 用户登录-注册


**接口地址**:`/user/login`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded,application/json`


**响应数据类型**:`*/*`


**接口描述**:<p>支持手机验证码登录或密码登录；首次登录自动注册并返回 Token</p>



**请求示例**:


```javascript
{
  "phone": "13800138000",
  "code": "123456",
  "password": "123456"
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userQO|手机号/密码/验证码登录请求参数|body|true|UserQO|UserQO|
|&emsp;&emsp;phone|手机号||true|string||
|&emsp;&emsp;code|短信验证码（验证码登录时必填）||false|string||
|&emsp;&emsp;password|登录密码（密码登录时必填）||false|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultString|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": ""
}
```


## 发送短信验证码


**接口地址**:`/user/code`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>向指定手机号发送短信验证码并缓存至 Redis，有效期5分钟</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|phone|手机号|query|true|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 根据ID查询用户基本信息


**接口地址**:`/user/{id}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据指定用户ID获取用户昵称和头像等信息</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|用户ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultUserDTO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||UserDTO|UserDTO|
|&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;nickName|用户昵称|string||
|&emsp;&emsp;icon|用户头像URL|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"id": 1,
		"nickName": "RateHub_user",
		"icon": "http://localhost:9000/ratehub/avatar/default.png"
	}
}
```


## 查询本月累计签到天数


**接口地址**:`/user/sign/total`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>统计当前登录用户本月已签到的总天数</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultLong|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|integer(int64)|integer(int64)|


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": 0
}
```


## 查询今日签到状态


**接口地址**:`/user/sign/status`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>判断当前登录用户今日是否已经签到</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|boolean||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": true
}
```


## 查询截至今日连续签到天数


**接口地址**:`/user/sign/count`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>从今日开始往前计算连续签到天数</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultLong|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|integer(int64)|integer(int64)|


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": 0
}
```


## 获取当前登录用户信息


**接口地址**:`/user/me`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取当前登录用户的基本信息（昵称、头像）</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultUserVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||UserVO|UserVO|
|&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;nickName|用户昵称|string||
|&emsp;&emsp;icon|用户头像URL|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"id": 1,
		"nickName": "RateHub_user",
		"icon": "http://localhost:9000/ratehub/avatar/default.png"
	}
}
```


## 获取用户详细资料


**接口地址**:`/user/info/{userId}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据用户ID获取详细资料（城市、简介、性别、生日等）</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userId|用户ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultUserInfoDTO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||UserInfoDTO|UserInfoDTO|
|&emsp;&emsp;userId|用户ID|integer(int64)||
|&emsp;&emsp;city|所在城市|string||
|&emsp;&emsp;introduce|个人介绍|string||
|&emsp;&emsp;gender|性别（0: 男, 1: 女）|integer(int32)||
|&emsp;&emsp;birthday|生日|string(date)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"userId": 1,
		"city": "杭州",
		"introduce": "热爱生活，记录美好日常",
		"gender": 0,
		"birthday": "2000-01-01"
	}
}
```


# 文件上传管理


## 上传日记图片


**接口地址**:`/upload/blog`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded,multipart/form-data`


**响应数据类型**:`*/*`


**接口描述**:<p>上传探店日记图片至 MinIO 对象存储并返回访问 URL</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|file|日记配图文件|query|true|file||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultString|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": ""
}
```


## 上传用户头像


**接口地址**:`/upload/avatar`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded,multipart/form-data`


**响应数据类型**:`*/*`


**接口描述**:<p>上传用户头像至 MinIO 对象存储并返回访问 URL</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|file|头像图片文件|query|true|file||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultString|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": ""
}
```


## 删除图片文件


**接口地址**:`/upload/blog/delete`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据图片的完整 URL 从 MinIO 中移除对应文件</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|name|待删除图片的完整 URL|query|true|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


# 用户关注管理


## 关注-取消关注用户


**接口地址**:`/follow/{userId}/{isFollow}`


**请求方式**:`PUT`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>更新关注关系并将关注数据同步至 Redis Set 以支持共同关注</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userId|目标用户ID|path|true|integer(int64)||
|isFollow|是否关注（true: 关注, false: 取关）|path|true|boolean||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 查询是否关注目标用户


**接口地址**:`/follow/or/not/{userId}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>判断当前登录用户是否已经关注了指定用户</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|userId|目标用户ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultBoolean|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|boolean||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": true
}
```


## 查询我的关注列表


**接口地址**:`/follow/of/me`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取当前登录用户关注的所有用户列表</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListUserVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|UserVO|
|&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;nickName|用户昵称|string||
|&emsp;&emsp;icon|用户头像URL|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"nickName": "RateHub_user",
			"icon": "http://localhost:9000/ratehub/avatar/default.png"
		}
	]
}
```


## 查询我的粉丝列表


**接口地址**:`/follow/fans/me`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取关注了当前登录用户的所有粉丝列表</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListUserVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|UserVO|
|&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;nickName|用户昵称|string||
|&emsp;&emsp;icon|用户头像URL|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"nickName": "RateHub_user",
			"icon": "http://localhost:9000/ratehub/avatar/default.png"
		}
	]
}
```


## 查询共同关注用户列表


**接口地址**:`/follow/common/{id}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>基于 Redis Set 求交集获取当前用户与目标用户的共同关注列表</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|目标用户ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListUserVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|UserVO|
|&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;nickName|用户昵称|string||
|&emsp;&emsp;icon|用户头像URL|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"nickName": "RateHub_user",
			"icon": "http://localhost:9000/ratehub/avatar/default.png"
		}
	]
}
```


# 探店日记管理


## 点赞-取消点赞日记


**接口地址**:`/blog/like/{id}`


**请求方式**:`PUT`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>基于 Redis ZSet 实现点赞与取消点赞，记录点赞时间并同步点赞数</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|日记ID|path|true|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 发布探店日记


**接口地址**:`/blog`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded,application/json`


**响应数据类型**:`*/*`


**接口描述**:<p>保存探店日记并推送到所有粉丝的 Feed 收件箱</p>



**请求示例**:


```javascript
{
  "shopId": 1,
  "title": "打卡西湖边这家绝美咖啡馆！",
  "images": "http://localhost:9000/ratehub/blog/1.jpg,http://localhost:9000/ratehub/blog/2.jpg",
  "content": "环境非常棒，服务态度好，推荐招牌冰美式和巴斯克蛋糕。"
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|blogQO|发布探店日记请求参数|body|true|BlogQO|BlogQO|
|&emsp;&emsp;shopId|关联商户ID||true|integer(int64)||
|&emsp;&emsp;title|日记标题||true|string||
|&emsp;&emsp;images|日记图片列表（逗号分隔的图片URL）||false|string||
|&emsp;&emsp;content|日记正文内容||false|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 查询探店日记详情


**接口地址**:`/blog/{id}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据日记ID查询日记详情，包含发布者信息及当前用户点赞状态</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|日记ID|path|true|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultBlogVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||BlogVO|BlogVO|
|&emsp;&emsp;id|日记ID|integer(int64)||
|&emsp;&emsp;shopId|商户ID|integer(int64)||
|&emsp;&emsp;userId|发布者用户ID|integer(int64)||
|&emsp;&emsp;name|发布者昵称|string||
|&emsp;&emsp;icon|发布者头像URL|string||
|&emsp;&emsp;title|日记标题|string||
|&emsp;&emsp;images|日记图片列表（逗号分隔的图片URL）|string||
|&emsp;&emsp;content|日记正文内容|string||
|&emsp;&emsp;liked|点赞数量|integer(int32)||
|&emsp;&emsp;comments|评论数量|integer(int32)||
|&emsp;&emsp;isLike|当前登录用户是否已点赞（true: 已点赞, false: 未点赞）|boolean||
|&emsp;&emsp;createTime|发布时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"id": 1,
		"shopId": 1,
		"userId": 1,
		"name": "RateHub_user",
		"icon": "http://localhost:9000/ratehub/avatar/default.png",
		"title": "打卡西湖边这家绝美咖啡馆！",
		"images": "http://localhost:9000/ratehub/blog/1.jpg,http://localhost:9000/ratehub/blog/2.jpg",
		"content": "环境非常棒，服务态度好，推荐招牌冰美式和巴斯克蛋糕。",
		"liked": 128,
		"comments": 36,
		"isLike": false,
		"createTime": ""
	}
}
```


## 删除探店日记


**接口地址**:`/blog/{id}`


**请求方式**:`DELETE`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>删除日记并从所有粉丝的 Feed 收件箱中移除</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|日记ID|path|true|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


## 分页查询指定用户的日记


**接口地址**:`/blog/of/user`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取指定用户发布的所有探店日记</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|用户ID|query|true|integer(int64)||
|current|页码|query|false|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListBlogOfMe|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|BlogOfMe|
|&emsp;&emsp;id|日记ID|integer(int64)||
|&emsp;&emsp;title|日记标题|string||
|&emsp;&emsp;images|日记图片列表（逗号分隔）|string||
|&emsp;&emsp;liked|点赞数量|integer(int32)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"title": "打卡西湖边这家绝美咖啡馆！",
			"images": "http://localhost:9000/ratehub/blog/1.jpg",
			"liked": 12
		}
	]
}
```


## 分页查询当前登录用户的日记


**接口地址**:`/blog/of/me`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取当前登录用户发布的所有探店日记</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|current|页码|query|false|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListBlogOfMe|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|BlogOfMe|
|&emsp;&emsp;id|日记ID|integer(int64)||
|&emsp;&emsp;title|日记标题|string||
|&emsp;&emsp;images|日记图片列表（逗号分隔）|string||
|&emsp;&emsp;liked|点赞数量|integer(int32)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"title": "打卡西湖边这家绝美咖啡馆！",
			"images": "http://localhost:9000/ratehub/blog/1.jpg",
			"liked": 12
		}
	]
}
```


## 滚动分页查询关注流 Feed


**接口地址**:`/blog/of/follow`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>基于 Redis ZSet 滚动分页拉取当前用户关注的博主发布的最新日记</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|lastId|上一次查询的最小时间戳（作为游标）|query|true|integer(int64)||
|offset|偏移量（与 minTime 相同的数量）|query|false|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultScrollResult|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||ScrollResult|ScrollResult|
|&emsp;&emsp;list|数据列表|array|BlogVO|
|&emsp;&emsp;&emsp;&emsp;id|日记ID|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;shopId|商户ID|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;userId|发布者用户ID|integer(int64)||
|&emsp;&emsp;&emsp;&emsp;name|发布者昵称|string||
|&emsp;&emsp;&emsp;&emsp;icon|发布者头像URL|string||
|&emsp;&emsp;&emsp;&emsp;title|日记标题|string||
|&emsp;&emsp;&emsp;&emsp;images|日记图片列表（逗号分隔的图片URL）|string||
|&emsp;&emsp;&emsp;&emsp;content|日记正文内容|string||
|&emsp;&emsp;&emsp;&emsp;liked|点赞数量|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;comments|评论数量|integer(int32)||
|&emsp;&emsp;&emsp;&emsp;isLike|当前登录用户是否已点赞（true: 已点赞, false: 未点赞）|boolean||
|&emsp;&emsp;&emsp;&emsp;createTime|发布时间|string(date-time)||
|&emsp;&emsp;minTime|本页最小时间戳（作为下一次查询的 lastId）|integer(int64)||
|&emsp;&emsp;offset|偏移量（与 minTime 相同的数量，作为下一次查询的 offset）|integer(int32)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"list": [
			{
				"id": 1,
				"shopId": 1,
				"userId": 1,
				"name": "RateHub_user",
				"icon": "http://localhost:9000/ratehub/avatar/default.png",
				"title": "打卡西湖边这家绝美咖啡馆！",
				"images": "http://localhost:9000/ratehub/blog/1.jpg,http://localhost:9000/ratehub/blog/2.jpg",
				"content": "环境非常棒，服务态度好，推荐招牌冰美式和巴斯克蛋糕。",
				"liked": 128,
				"comments": 36,
				"isLike": false,
				"createTime": ""
			}
		],
		"minTime": 1724500000000,
		"offset": 1
	}
}
```


## 查询日记点赞用户列表


**接口地址**:`/blog/likes/{id}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取点赞时间最早的前5名点赞用户</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|日记ID|path|true|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListUserVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|UserVO|
|&emsp;&emsp;id|用户ID|integer(int64)||
|&emsp;&emsp;nickName|用户昵称|string||
|&emsp;&emsp;icon|用户头像URL|string||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"nickName": "RateHub_user",
			"icon": "http://localhost:9000/ratehub/avatar/default.png"
		}
	]
}
```


## 查询热门日记列表


**接口地址**:`/blog/hot`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>分页查询热门探店日记</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|current|页码|query|true|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListBlogVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|BlogVO|
|&emsp;&emsp;id|日记ID|integer(int64)||
|&emsp;&emsp;shopId|商户ID|integer(int64)||
|&emsp;&emsp;userId|发布者用户ID|integer(int64)||
|&emsp;&emsp;name|发布者昵称|string||
|&emsp;&emsp;icon|发布者头像URL|string||
|&emsp;&emsp;title|日记标题|string||
|&emsp;&emsp;images|日记图片列表（逗号分隔的图片URL）|string||
|&emsp;&emsp;content|日记正文内容|string||
|&emsp;&emsp;liked|点赞数量|integer(int32)||
|&emsp;&emsp;comments|评论数量|integer(int32)||
|&emsp;&emsp;isLike|当前登录用户是否已点赞（true: 已点赞, false: 未点赞）|boolean||
|&emsp;&emsp;createTime|发布时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"shopId": 1,
			"userId": 1,
			"name": "RateHub_user",
			"icon": "http://localhost:9000/ratehub/avatar/default.png",
			"title": "打卡西湖边这家绝美咖啡馆！",
			"images": "http://localhost:9000/ratehub/blog/1.jpg,http://localhost:9000/ratehub/blog/2.jpg",
			"content": "环境非常棒，服务态度好，推荐招牌冰美式和巴斯克蛋糕。",
			"liked": 128,
			"comments": 36,
			"isLike": false,
			"createTime": ""
		}
	]
}
```


# 优惠券订单管理


## 秒杀下单优惠券


**接口地址**:`/voucher-order/seckill/{id}`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>基于 Redis Lua 脚本预减库存与一人一单校验，RabbitMQ 异步创建订单</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|秒杀优惠券ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultLong|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|integer(int64)|integer(int64)|


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": 0
}
```


## 购买普通优惠券


**接口地址**:`/voucher-order/normal/{id}`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>购买指定普通代金券并生成订单</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|优惠券ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultLong|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|integer(int64)|integer(int64)|


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": 0
}
```


## 查询我的优惠券订单列表


**接口地址**:`/voucher-order/my`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取当前登录用户购买的所有优惠券订单</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListVoucherOrderVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|VoucherOrderVO|
|&emsp;&emsp;id|订单ID|integer(int64)||
|&emsp;&emsp;shopId|商户ID|integer(int64)||
|&emsp;&emsp;voucherId|优惠券ID|integer(int64)||
|&emsp;&emsp;title|优惠券标题|string||
|&emsp;&emsp;payValue|支付金额（分）|integer(int64)||
|&emsp;&emsp;actualValue|抵扣金额（分）|integer(int64)||
|&emsp;&emsp;type|优惠券类型（0: 普通券, 1: 秒杀券）|integer(int32)||
|&emsp;&emsp;status|订单状态（1: 未支付, 2: 已支付, 3: 已核销, 4: 已取消, 5: 退款中, 6: 已退款）|integer(int32)||
|&emsp;&emsp;createTime|下单时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 10023456789,
			"shopId": 1,
			"voucherId": 1,
			"title": "50元代金券",
			"payValue": 4500,
			"actualValue": 5000,
			"type": 1,
			"status": 2,
			"createTime": ""
		}
	]
}
```


# 优惠券管理


## 查询商户的优惠券列表


**接口地址**:`/voucher/list/{shopId}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据商户ID查询该商户下的所有普通优惠券与秒杀优惠券</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|shopId|商户ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListVoucherVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|VoucherVO|
|&emsp;&emsp;id|优惠券ID|integer(int64)||
|&emsp;&emsp;shopId|商铺ID|integer(int64)||
|&emsp;&emsp;title|代金券标题|string||
|&emsp;&emsp;subTitle|副标题|string||
|&emsp;&emsp;rules|使用规则|string||
|&emsp;&emsp;payValue|支付金额（分）|integer(int64)||
|&emsp;&emsp;actualValue|抵扣金额（分）|integer(int64)||
|&emsp;&emsp;type|优惠券类型（0: 普通券, 1: 秒杀券）|integer(int32)||
|&emsp;&emsp;stock|库存|integer(int32)||
|&emsp;&emsp;beginTime|生效时间（秒杀券适用）|string(date-time)||
|&emsp;&emsp;endTime|失效时间（秒杀券适用）|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"shopId": 1,
			"title": "50元代金券",
			"subTitle": "全场通用，除烟酒饮料",
			"rules": "周一至周日可用，单次最多叠加2张",
			"payValue": 4500,
			"actualValue": 5000,
			"type": 1,
			"stock": 100,
			"beginTime": "",
			"endTime": ""
		}
	]
}
```


# UV 统计管理


## 查询平台 UV 统计数据


**接口地址**:`/uv/stats`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>获取今日(Daily)、近7天(Weekly)、近30天(Monthly)去重后的独立访客数（公开接口，无需登录）</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultUvStatsVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||UvStatsVO|UvStatsVO|
|&emsp;&emsp;daily|今日独立访客数 (Daily UV)|integer(int64)||
|&emsp;&emsp;weekly|近 7 天累计独立访客数（多日 HLL 合并去重后的基数）|integer(int64)||
|&emsp;&emsp;monthly|近 30 天累计独立访客数（多日 HLL 合并去重后的基数）|integer(int64)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"daily": 1250,
		"weekly": 6820,
		"monthly": 24500
	}
}
```


# 日记评论管理


## 查询日记评论列表


**接口地址**:`/blog-comments`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据日记ID查询该日记下的所有评论</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|blogId|日记ID|query|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListBlogCommentVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|BlogCommentVO|
|&emsp;&emsp;id|评论ID|integer(int64)||
|&emsp;&emsp;userId|评论者用户ID|integer(int64)||
|&emsp;&emsp;blogId|所属日记ID|integer(int64)||
|&emsp;&emsp;parentId|父评论ID（0 表示顶级评论）|integer(int64)||
|&emsp;&emsp;content|评论内容|string||
|&emsp;&emsp;createTime|评论时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"userId": 1,
			"blogId": 1,
			"parentId": 0,
			"content": "这家店真的很好吃！",
			"createTime": ""
		}
	]
}
```


## 发表日记评论


**接口地址**:`/blog-comments`


**请求方式**:`POST`


**请求数据类型**:`application/x-www-form-urlencoded,application/json`


**响应数据类型**:`*/*`


**接口描述**:<p>对指定探店日记发表评论或回复其他评论</p>



**请求示例**:


```javascript
{
  "blogId": 1,
  "content": "看起来很不错，下次也去试试！"
}
```


**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|blogCommentQO|发表日记评论请求参数|body|true|BlogCommentQO|BlogCommentQO|
|&emsp;&emsp;blogId|日记ID||true|integer(int64)||
|&emsp;&emsp;content|评论内容||true|string||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultVoid|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|object||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {}
}
```


# 商户类型管理


## 查询商户分类列表


**接口地址**:`/shop-type/list`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>查询所有商户类型分类列表（优先从 Redis 缓存获取）</p>



**请求参数**:


暂无


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListShopType|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|ShopType|
|&emsp;&emsp;id|类型ID|integer(int64)||
|&emsp;&emsp;name|类型名称|string||
|&emsp;&emsp;icon|类型图标URL|string||
|&emsp;&emsp;sort|排序序号|integer(int32)||
|&emsp;&emsp;createTime|创建时间|string(date-time)||
|&emsp;&emsp;updateTime|更新时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"name": "美食",
			"icon": "/icons/food.png",
			"sort": 1,
			"createTime": "",
			"updateTime": ""
		}
	]
}
```


# 商户管理


## 查询商户详情（含缓存优化）


**接口地址**:`/shop/{id}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据商户ID查询商户详情，优先从 Redis 缓存获取并防击穿/穿透</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|商户ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultShop|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||Shop|Shop|
|&emsp;&emsp;id|商户ID|integer(int64)||
|&emsp;&emsp;name|商户名称|string||
|&emsp;&emsp;typeId|商户类型ID|integer(int64)||
|&emsp;&emsp;images|商户图片|string||
|&emsp;&emsp;area|所属商圈/区域|string||
|&emsp;&emsp;address|详细地址|string||
|&emsp;&emsp;x|经度|string||
|&emsp;&emsp;y|纬度|string||
|&emsp;&emsp;avgPrice|人均消费（分）|integer(int64)||
|&emsp;&emsp;sold|销量/已售数量|integer(int32)||
|&emsp;&emsp;comments|评价数量|integer(int32)||
|&emsp;&emsp;score|评分（得分乘以10）|integer(int32)||
|&emsp;&emsp;openHours|营业时间|string||
|&emsp;&emsp;createTime|创建时间|string(date-time)||
|&emsp;&emsp;updateTime|更新时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"id": 1,
		"name": "星巴克咖啡 (西湖店)",
		"typeId": 1,
		"images": "http://localhost:9000/ratehub/shop/1.jpg",
		"area": "西湖风景名胜区",
		"address": "西湖区南山路100号",
		"x": "120.149192",
		"y": "30.316078",
		"avgPrice": 4500,
		"sold": 1024,
		"comments": 580,
		"score": 45,
		"openHours": "10:00-22:00",
		"createTime": "",
		"updateTime": ""
	}
}
```


## 按类型与地理位置分页查询商户


**接口地址**:`/shop/of/type`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>支持按类型分类、经纬度距离（Redis GEO）、评价/评分/销量排序查询商户列表</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|queryQO|商户列表查询参数（支持类型与地理位置搜索）|query|true|ShopQueryQO|ShopQueryQO|
|&emsp;&emsp;typeId|商户类型ID||false|integer(int32)||
|&emsp;&emsp;current|页码（默认第1页）||false|integer(int32)||
|&emsp;&emsp;sortBy|排序字段（如 comments、score、sold）||false|string||
|&emsp;&emsp;distance|搜索范围最大距离（米）||false|integer(int32)||
|&emsp;&emsp;x|经度（默认杭州市拱墅区经度）||false|number(double)||
|&emsp;&emsp;y|纬度（默认杭州市拱墅区纬度）||false|number(double)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListShopVO|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|ShopVO|
|&emsp;&emsp;id|商户ID|integer(int64)||
|&emsp;&emsp;name|商户名称|string||
|&emsp;&emsp;typeId|商户类型ID|integer(int64)||
|&emsp;&emsp;images|商户图片（多张逗号分隔）|string||
|&emsp;&emsp;area|所属商圈/区域|string||
|&emsp;&emsp;address|详细地址|string||
|&emsp;&emsp;x|经度|string||
|&emsp;&emsp;y|纬度|string||
|&emsp;&emsp;avgPrice|人均消费（分）|integer(int64)||
|&emsp;&emsp;sold|销量/已售数量|integer(int32)||
|&emsp;&emsp;comments|评价数量|integer(int32)||
|&emsp;&emsp;score|评分（得分乘以10，如45代表4.5分）|integer(int32)||
|&emsp;&emsp;openHours|营业时间|string||
|&emsp;&emsp;hasVoucher|是否存在可用优惠券|boolean||
|&emsp;&emsp;distance|与当前定位的距离（米）|number(double)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"name": "星巴克咖啡 (西湖店)",
			"typeId": 1,
			"images": "http://localhost:9000/ratehub/shop/1.jpg",
			"area": "西湖风景名胜区",
			"address": "西湖区南山路100号",
			"x": "120.149192",
			"y": "30.316078",
			"avgPrice": 4500,
			"sold": 1024,
			"comments": 580,
			"score": 45,
			"openHours": "10:00-22:00",
			"hasVoucher": true,
			"distance": 350.5
		}
	]
}
```


## 按名称模糊搜索商户


**接口地址**:`/shop/of/name`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>根据商户名称关键字进行分页模糊匹配查询</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|name|商户名称关键字|query|true|string||
|current|页码|query|false|integer(int32)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultListShop|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data|响应业务数据|array|Shop|
|&emsp;&emsp;id|商户ID|integer(int64)||
|&emsp;&emsp;name|商户名称|string||
|&emsp;&emsp;typeId|商户类型ID|integer(int64)||
|&emsp;&emsp;images|商户图片|string||
|&emsp;&emsp;area|所属商圈/区域|string||
|&emsp;&emsp;address|详细地址|string||
|&emsp;&emsp;x|经度|string||
|&emsp;&emsp;y|纬度|string||
|&emsp;&emsp;avgPrice|人均消费（分）|integer(int64)||
|&emsp;&emsp;sold|销量/已售数量|integer(int32)||
|&emsp;&emsp;comments|评价数量|integer(int32)||
|&emsp;&emsp;score|评分（得分乘以10）|integer(int32)||
|&emsp;&emsp;openHours|营业时间|string||
|&emsp;&emsp;createTime|创建时间|string(date-time)||
|&emsp;&emsp;updateTime|更新时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": [
		{
			"id": 1,
			"name": "星巴克咖啡 (西湖店)",
			"typeId": 1,
			"images": "http://localhost:9000/ratehub/shop/1.jpg",
			"area": "西湖风景名胜区",
			"address": "西湖区南山路100号",
			"x": "120.149192",
			"y": "30.316078",
			"avgPrice": 4500,
			"sold": 1024,
			"comments": 580,
			"score": 45,
			"openHours": "10:00-22:00",
			"createTime": "",
			"updateTime": ""
		}
	]
}
```


## 直接查询数据库商户（无缓存对比）


**接口地址**:`/shop/no-cache/{id}`


**请求方式**:`GET`


**请求数据类型**:`application/x-www-form-urlencoded`


**响应数据类型**:`*/*`


**接口描述**:<p>绕过 Redis 直接查询数据库，用于性能基准对比</p>



**请求参数**:


| 参数名称 | 参数说明 | 请求类型    | 是否必须 | 数据类型 | schema |
| -------- | -------- | ----- | -------- | -------- | ------ |
|id|商户ID|path|true|integer(int64)||


**响应状态**:


| 状态码 | 说明 | schema |
| -------- | -------- | ----- | 
|200|OK|ResultShop|


**响应参数**:


| 参数名称 | 参数说明 | 类型 | schema |
| -------- | -------- | ----- |----- | 
|code|响应状态码，200 为成功，其余为具体错误码|integer(int32)|integer(int32)|
|message|响应提示信息|string||
|data||Shop|Shop|
|&emsp;&emsp;id|商户ID|integer(int64)||
|&emsp;&emsp;name|商户名称|string||
|&emsp;&emsp;typeId|商户类型ID|integer(int64)||
|&emsp;&emsp;images|商户图片|string||
|&emsp;&emsp;area|所属商圈/区域|string||
|&emsp;&emsp;address|详细地址|string||
|&emsp;&emsp;x|经度|string||
|&emsp;&emsp;y|纬度|string||
|&emsp;&emsp;avgPrice|人均消费（分）|integer(int64)||
|&emsp;&emsp;sold|销量/已售数量|integer(int32)||
|&emsp;&emsp;comments|评价数量|integer(int32)||
|&emsp;&emsp;score|评分（得分乘以10）|integer(int32)||
|&emsp;&emsp;openHours|营业时间|string||
|&emsp;&emsp;createTime|创建时间|string(date-time)||
|&emsp;&emsp;updateTime|更新时间|string(date-time)||


**响应示例**:
```javascript
{
	"code": 200,
	"message": "操作成功",
	"data": {
		"id": 1,
		"name": "星巴克咖啡 (西湖店)",
		"typeId": 1,
		"images": "http://localhost:9000/ratehub/shop/1.jpg",
		"area": "西湖风景名胜区",
		"address": "西湖区南山路100号",
		"x": "120.149192",
		"y": "30.316078",
		"avgPrice": 4500,
		"sold": 1024,
		"comments": 580,
		"score": 45,
		"openHours": "10:00-22:00",
		"createTime": "",
		"updateTime": ""
	}
}
```