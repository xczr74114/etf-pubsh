# ETF数据获取接口说明

## 1. 数据源概述

本方案使用两个主要数据源来获取ETF数据：

1. **新浪财经API**：获取ETF的实时交易数据
2. **AKShare**：获取ETF对应的指数PE数据

## 2. 新浪财经API - 交易数据获取

### 2.1 接口说明

**基础URL**：`https://hq.sinajs.cn/list=`

**请求方式**：GET

**参数说明**：
- `list`：ETF代码，格式为 `sh{代码}` 或 `sz{代码}`

**返回格式**：JavaScript变量定义，格式如下：
```javascript
var hq_str_sh510300="沪深300ETF华泰柏瑞,4.751,4.75,4.734,4.754,4.712,0,0,400428971,1892893552.0,62000,4.733,0,0,0,0,83200,4.73,0,0,0,0,0,0,0,0,0,0,2026-02-26,11:30:00,0";
```

### 2.2 数据字段说明

| 字段索引 | 字段名称 | 说明 |
|---------|---------|------|
| 0 | 基金名称 | ETF名称 |
| 1 | 开盘价 | 当日开盘价 |
| 2 | 昨日收盘价 | 前一个交易日收盘价 |
| 3 | 当前价格 | 最新成交价 |
| 4 | 最高价 | 当日最高价 |
| 5 | 最低价 | 当日最低价 |
| 8 | 成交量 | 单位：手 |
| 9 | 成交额 | 单位：元 |
| 10 | 买一量 | 买一委托量 |
| 11 | 买一价 | 买一委托价格 |
| 16 | 卖一量 | 卖一委托量 |
| 17 | 卖一价 | 卖一委托价格 |
| 30 | 交易日期 | 格式：YYYY-MM-DD |
| 31 | 交易时间 | 格式：HH:MM:SS |

### 2.3 代码示例

```python
import requests

# ETF代码映射
etf_codes = {
    "510300": "sh510300",  # 沪深300ETF
    "510500": "sh510500",  # 中证500ETF
    "513500": "sh513500",  # 标普500ETF
    "159941": "sz159941"   # 纳指100ETF
}

def fetch_etf_data(code):
    """从新浪财经获取ETF交易数据"""
    sina_code = etf_codes.get(code)
    if not sina_code:
        return None
    
    url = f"https://hq.sinajs.cn/list={sina_code}"
    
    headers = {
        'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36',
        'Referer': 'https://finance.sina.com.cn/'
    }
    
    response = requests.get(url, headers=headers, timeout=10)
    response.encoding = 'gb2312'
    
    if response.status_code == 200:
        data = response.text
        # 解析数据
        data_part = data.split('=')[1].strip('"')
        fields = data_part.split(',')
        
        etf_data = {
            "fundCode": code,
            "fundName": fields[0],
            "currentPrice": float(fields[3]),
            "openPrice": float(fields[1]),
            "prevClose": float(fields[2]),
            "highPrice": float(fields[4]),
            "lowPrice": float(fields[5]),
            "volume": int(fields[8]),
            "amount": float(fields[9]),
            "buy1Price": float(fields[11]),
            "buy1Volume": int(fields[10]),
            "sell1Price": float(fields[17]),
            "sell1Volume": int(fields[16]),
            "tradeDate": fields[30],
            "tradeTime": fields[31],
            "change": float(fields[3]) - float(fields[2]),
            "changePercent": (float(fields[3]) - float(fields[2])) / float(fields[2]) * 100
        }
        return etf_data
    return None
```

## 3. AKShare - PE数据获取

### 3.1 接口说明

**函数**：`ak.stock_index_pe_lg(symbol)`

**参数说明**：
- `symbol`：指数名称，支持 "沪深300"、"中证500" 等

**返回格式**：Pandas DataFrame，包含以下字段：
- 日期：交易日期
- 指数：指数代码
- 等权静态市盈率：等权计算的静态市盈率
- 静态市盈率：加权计算的静态市盈率
- 静态市盈率中位数：中位数静态市盈率
- 等权滚动市盈率：等权计算的滚动市盈率
- 滚动市盈率：加权计算的滚动市盈率
- 滚动市盈率中位数：中位数滚动市盈率

### 3.2 代码示例

```python
import akshare as ak

def fetch_pe_data(code):
    """获取ETF对应的指数PE数据"""
    # ETF对应的指数名称
    index_map = {
        "510300": "沪深300",
        "510500": "中证500"
    }
    
    index_name = index_map.get(code)
    if not index_name:
        return None
    
    try:
        pe_data = ak.stock_index_pe_lg(symbol=index_name)
        if not pe_data.empty:
            # 获取最新的滚动市盈率
            if '滚动市盈率' in pe_data.columns:
                latest_pe = pe_data['滚动市盈率'].iloc[-1]
                return latest_pe
        return None
    except Exception as e:
        print(f"获取PE数据失败: {e}")
        return None
```

## 4. 完整数据获取流程

### 4.1 步骤说明

1. **获取交易数据**：使用新浪财经API获取ETF的实时交易数据
2. **获取PE数据**：使用AKShare获取ETF对应的指数PE数据
3. **数据整合**：将交易数据和PE数据整合为完整的ETF数据
4. **数据存储**：将数据存储到数据库或文件中

### 4.2 完整代码示例

```python
import requests
import json
from datetime import datetime
import time
import akshare as ak

# 新浪财经API获取交易数据
def fetch_trade_data(code):
    # 实现见2.3节
    pass

# AKShare获取PE数据
def fetch_pe_data(code):
    # 实现见3.2节
    pass

# 完整数据获取
def fetch_complete_etf_data(code):
    """获取ETF完整数据（交易数据 + PE数据）"""
    # 获取交易数据
    trade_data = fetch_trade_data(code)
    if not trade_data:
        return None
    
    # 获取PE数据
    pe = fetch_pe_data(code)
    if pe:
        trade_data["pe"] = pe
    
    return trade_data

# 批量获取所有ETF数据
def fetch_all_etf_data():
    etf_codes = ["510300", "510500", "513500", "159941"]
    all_data = []
    
    for code in etf_codes:
        data = fetch_complete_etf_data(code)
        if data:
            all_data.append(data)
        time.sleep(1)  # 避免请求过于频繁
    
    return all_data
```

## 5. 定时任务配置

### 5.1 建议的定时任务

| 时间 | 任务 | 说明 |
|------|------|------|
| 17:00 | 获取A股ETF数据 | 包括交易数据和PE数据 |
| 22:00 | 获取美股ETF数据 | 包括交易数据和溢价率数据 |

### 5.2 定时任务实现

```java
@Scheduled(cron = "0 0 17 * * ?")
public void fetchAStockEtfData() {
    // 获取A股ETF数据
    List<String> codes = Arrays.asList("510300", "510500");
    for (String code : codes) {
        fetchEtfData(code);
    }
}

@Scheduled(cron = "0 0 22 * * ?")
public void fetchUsStockEtfData() {
    // 获取美股ETF数据
    List<String> codes = Arrays.asList("513500", "159941");
    for (String code : codes) {
        fetchEtfData(code);
    }
}
```

## 6. 数据存储结构

### 6.1 ETF基金表

| 字段名 | 数据类型 | 说明 |
|-------|---------|------|
| id | BIGINT | 主键 |
| fund_code | VARCHAR(10) | 基金代码 |
| fund_name | VARCHAR(50) | 基金名称 |
| latest_price | DECIMAL(10,4) | 最新价格 |
| change_percent | DECIMAL(10,4) | 涨跌幅 |
| volume | BIGINT | 成交量 |
| amount | DECIMAL(20,2) | 成交额 |
| pe | DECIMAL(10,2) | 市盈率 |
| trade_date | DATE | 交易日期 |
| trade_time | TIME | 交易时间 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

### 6.2 交易历史表

| 字段名 | 数据类型 | 说明 |
|-------|---------|------|
| id | BIGINT | 主键 |
| etf_id | BIGINT | ETF基金ID |
| trade_date | DATE | 交易日期 |
| open_price | DECIMAL(10,4) | 开盘价 |
| high_price | DECIMAL(10,4) | 最高价 |
| low_price | DECIMAL(10,4) | 最低价 |
| close_price | DECIMAL(10,4) | 收盘价 |
| volume | BIGINT | 成交量 |
| amount | DECIMAL(20,2) | 成交额 |
| change | DECIMAL(10,4) | 涨跌额 |
| change_percent | DECIMAL(10,4) | 涨跌幅 |
| pe | DECIMAL(10,2) | 市盈率 |
| created_at | TIMESTAMP | 创建时间 |
| updated_at | TIMESTAMP | 更新时间 |

## 7. 异常处理和容错机制

### 7.1 异常处理

```python
def fetch_data_with_retry(func, max_retries=3, retry_interval=1):
    """带重试机制的数据获取函数"""
    for attempt in range(max_retries):
        try:
            result = func()
            if result:
                return result
        except Exception as e:
            print(f"第 {attempt + 1} 次尝试失败: {e}")
        time.sleep(retry_interval)
    return None
```

### 7.2 数据源切换

```python
def get_etf_data(code):
    """获取ETF数据，支持数据源切换"""
    # 尝试从主要数据源获取
    data = fetch_from_primary_source(code)
    if data:
        return data
    
    # 尝试从备用数据源获取
    data = fetch_from_backup_source(code)
    if data:
        return data
    
    # 返回模拟数据或空数据
    return generate_mock_data(code)
```

## 8. 总结

本方案通过组合使用新浪财经API和AKShare，实现了ETF数据的完整获取：

1. **新浪财经API**：提供实时交易数据，包括价格、成交量、成交额等
2. **AKShare**：提供A股ETF对应的指数PE数据
3. **多数据源集成**：提高数据获取的可靠性和完整性
4. **定时任务**：确保数据的及时更新

通过这种组合方式，我们可以获取到ETF的完整数据，为投资决策提供有力支持。
