import sys
import json
import time
import pymysql
import pandas as pd
import akshare as ak
from datetime import datetime

# 设置输出编码为UTF-8
if sys.platform == 'win32':
    import codecs
    sys.stdout = codecs.getwriter('utf-8')(sys.stdout.buffer, 'strict')
    sys.stderr = codecs.getwriter('utf-8')(sys.stderr.buffer, 'strict')

# 数据库配置
DB_CONFIG = {
    'host': '192.168.2.118',
    'port': 13306,
    'user': 'root',
    'password': '123456',
    'database': 'fanlab_etf_push',
    'charset': 'utf8mb4'
}


def get_connection():
    """获取数据库连接"""
    return pymysql.connect(**DB_CONFIG)


def get_etf_index_mapping(cursor, etf_codes):
    """
    从数据库查询ETF与指数的映射关系

    Args:
        cursor: 数据库游标
        etf_codes: ETF代码列表

    Returns:
        dict: ETF代码到指数名称的映射 {etf_code: index_name}
    """
    try:
        placeholders = ','.join(['%s'] * len(etf_codes))
        sql = f"SELECT fund_code, index_name FROM etf_fund_info WHERE fund_code IN ({placeholders})"
        cursor.execute(sql, etf_codes)

        mapping = {}
        for row in cursor.fetchall():
            mapping[row[0]] = row[1]

        return mapping

    except Exception as e:
        print(f"查询ETF与指数映射关系失败: {e}")
        return {}


def fetch_etf_trade_data(etf_code, max_retries=3, retry_delay=30):
    """
    获取ETF交易数据

    Args:
        etf_code: ETF代码
        max_retries: 最大重试次数
        retry_delay: 重试间隔（秒）

    Returns:
        pd.DataFrame or None: 交易数据
    """
    for attempt in range(1, max_retries + 1):
        try:
            print(f"获取ETF {etf_code} 交易数据... (第{attempt}次尝试)")

            # 新浪财经接口需要带市场前缀
            if etf_code.startswith('5'):
                sina_code = 'sh' + etf_code
            else:
                sina_code = 'sz' + etf_code

            # 获取历史数据（最新一条即为最新交易日）
            df = ak.fund_etf_hist_sina(symbol=sina_code)

            if df.empty:
                print(f"  警告：ETF {etf_code} 交易数据为空")
                return None

            # 只取最新一条数据（最新交易日）
            latest_data = df.iloc[-1].to_frame().T
            print(f"  获取到交易数据，日期: {latest_data['date'].iloc[0]}")

            return latest_data

        except Exception as e:
            print(f"  获取ETF {etf_code} 交易数据失败: {e}")
            if attempt < max_retries:
                print(f"  等待 {retry_delay} 秒后重试...")
                time.sleep(retry_delay)
            else:
                print(f"  已达到最大重试次数，放弃获取ETF {etf_code} 交易数据")
                return None

    return None


def fetch_index_pe_data(index_name, max_retries=3, retry_delay=30):
    """
    获取指数PE数据

    Args:
        index_name: 指数名称
        max_retries: 最大重试次数
        retry_delay: 重试间隔（秒）

    Returns:
        pd.DataFrame or None: PE数据
    """
    for attempt in range(1, max_retries + 1):
        try:
            print(f"获取指数 {index_name} PE数据... (第{attempt}次尝试)")

            # 获取指数PE历史数据
            df = ak.stock_index_pe_lg(symbol=index_name)

            if df.empty:
                print(f"  警告：指数 {index_name} PE数据为空")
                return None

            # 只取最新一条数据（最新交易日）
            latest_data = df.iloc[-1].to_frame().T
            print(f"  获取到PE数据，日期: {latest_data['日期'].iloc[0] if '日期' in latest_data.columns else latest_data['date'].iloc[0]}")

            return latest_data

        except Exception as e:
            print(f"  获取指数 {index_name} PE数据失败: {e}")
            if attempt < max_retries:
                print(f"  等待 {retry_delay} 秒后重试...")
                time.sleep(retry_delay)
            else:
                print(f"  已达到最大重试次数，放弃获取指数 {index_name} PE数据")
                return None

    return None


def save_etf_trade_data(conn, etf_code, trade_data):
    """
    保存ETF交易数据到数据库

    Args:
        conn: 数据库连接
        etf_code: ETF代码
        trade_data: 交易数据

    Returns:
        int: 插入或更新的数据条数
    """
    cursor = conn.cursor()

    try:
        if trade_data is None or trade_data.empty:
            return 0

        row = trade_data.iloc[0]

        # 解析日期
        date_value = row['date']
        if pd.isna(date_value):
            return 0

        if isinstance(date_value, pd.Timestamp):
            date_str = date_value.strftime('%Y-%m-%d')
        else:
            date_str = str(date_value)

        # 获取当前时间
        current_time = datetime.now().strftime('%Y-%m-%d %H:%M:%S')

        # 检查是否已存在相同 fund_code 和 date 的记录
        check_sql = "SELECT id FROM etf_history_data WHERE fund_code = %s AND date = %s"
        cursor.execute(check_sql, (etf_code, date_str))
        existing_record = cursor.fetchone()

        if existing_record:
            # 更新现有记录
            update_sql = """
            UPDATE etf_history_data SET
                open = %s, high = %s, low = %s, close = %s, volume = %s, amount = %s,
                updated_at = %s
            WHERE fund_code = %s AND date = %s
            """
            values = (
                float(row['open']) if not pd.isna(row['open']) else None,
                float(row['high']) if not pd.isna(row['high']) else None,
                float(row['low']) if not pd.isna(row['low']) else None,
                float(row['close']) if not pd.isna(row['close']) else None,
                int(row['volume']) if not pd.isna(row['volume']) else None,
                float(row['amount']) if not pd.isna(row['amount']) else None,
                current_time,
                etf_code,
                date_str
            )
            cursor.execute(update_sql, values)
            conn.commit()
            print(f"  ETF交易数据已更新: {etf_code} - {date_str}")
            return 1
        else:
            # 插入新记录
            insert_sql = """
            INSERT INTO etf_history_data (
                fund_code, date, open, high, low, close, volume, amount, created_at, updated_at
            ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
            """
            values = (
                etf_code,
                date_str,
                float(row['open']) if not pd.isna(row['open']) else None,
                float(row['high']) if not pd.isna(row['high']) else None,
                float(row['low']) if not pd.isna(row['low']) else None,
                float(row['close']) if not pd.isna(row['close']) else None,
                int(row['volume']) if not pd.isna(row['volume']) else None,
                float(row['amount']) if not pd.isna(row['amount']) else None,
                current_time,
                current_time
            )
            cursor.execute(insert_sql, values)
            conn.commit()
            print(f"  ETF交易数据已插入: {etf_code} - {date_str}")
            return 1

    except Exception as e:
        conn.rollback()
        print(f"  保存ETF交易数据失败: {e}")
        return 0
    finally:
        cursor.close()


def save_index_pe_data(conn, index_name, etf_code, pe_data):
    """
    保存指数PE数据到数据库

    Args:
        conn: 数据库连接
        index_name: 指数名称
        etf_code: ETF代码
        pe_data: PE数据

    Returns:
        int: 插入或更新的数据条数
    """
    cursor = conn.cursor()

    try:
        if pe_data is None or pe_data.empty:
            return 0

        row = pe_data.iloc[0]

        # 解析日期
        date_key = '日期' if '日期' in pe_data.columns else 'date'
        date_value = row[date_key]

        if pd.isna(date_value):
            return 0

        if isinstance(date_value, pd.Timestamp):
            date_str = date_value.strftime('%Y-%m-%d')
        else:
            date_str = str(date_value)

        # 从PE数据中获取"指数"列的值作为index_value
        index_value = row.get('指数')
        if pd.isna(index_value):
            print(f"  错误：PE数据中没有指数值")
            return 0

        # 获取当前时间
        current_time = datetime.now().strftime('%Y-%m-%d %H:%M:%S')

        # 检查是否已存在相同 fund_code 和 date 的记录
        check_sql = "SELECT id FROM index_pe_history WHERE fund_code = %s AND date = %s"
        cursor.execute(check_sql, (etf_code, date_str))
        existing_record = cursor.fetchone()

        if existing_record:
            # 更新现有记录
            update_sql = """
            UPDATE index_pe_history SET
                index_value = %s,
                equal_weight_static_pe = %s,
                static_pe = %s,
                static_pe_median = %s,
                equal_weight_ttm_pe = %s,
                ttm_pe = %s,
                ttm_pe_median = %s,
                updated_at = %s
            WHERE fund_code = %s AND date = %s
            """
            values = (
                float(index_value),
                float(row['等权静态市盈率']) if not pd.isna(row['等权静态市盈率']) else None,
                float(row['静态市盈率']) if not pd.isna(row['静态市盈率']) else None,
                float(row['静态市盈率中位数']) if not pd.isna(row['静态市盈率中位数']) else None,
                float(row['等权滚动市盈率']) if not pd.isna(row['等权滚动市盈率']) else None,
                float(row['滚动市盈率']) if not pd.isna(row['滚动市盈率']) else None,
                float(row['滚动市盈率中位数']) if not pd.isna(row['滚动市盈率中位数']) else None,
                current_time,
                etf_code,
                date_str
            )
            cursor.execute(update_sql, values)
            conn.commit()
            print(f"  指数PE数据已更新: {etf_code} - {date_str}")
            return 1
        else:
            # 插入新记录
            insert_sql = """
            INSERT INTO index_pe_history (
                index_value, date,
                equal_weight_static_pe, static_pe, static_pe_median,
                equal_weight_ttm_pe, ttm_pe, ttm_pe_median, fund_code,
                created_at, updated_at
            ) VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
            """
            values = (
                float(index_value),
                date_str,
                float(row['等权静态市盈率']) if not pd.isna(row['等权静态市盈率']) else None,
                float(row['静态市盈率']) if not pd.isna(row['静态市盈率']) else None,
                float(row['静态市盈率中位数']) if not pd.isna(row['静态市盈率中位数']) else None,
                float(row['等权滚动市盈率']) if not pd.isna(row['等权滚动市盈率']) else None,
                float(row['滚动市盈率']) if not pd.isna(row['滚动市盈率']) else None,
                float(row['滚动市盈率中位数']) if not pd.isna(row['滚动市盈率中位数']) else None,
                etf_code,
                current_time,
                current_time
            )
            cursor.execute(insert_sql, values)
            conn.commit()
            print(f"  指数PE数据已插入: {etf_code} - {date_str}")
            return 1

    except Exception as e:
        conn.rollback()
        print(f"  保存指数PE数据失败: {e}")
        return 0
    finally:
        cursor.close()


def process_etf_data(etf_code, index_name):
    """
    处理单个ETF的数据更新

    Args:
        etf_code: ETF代码
        index_name: 指数名称

    Returns:
        tuple: (success, message)
    """
    try:
        conn = get_connection()
        cursor = conn.cursor()

        # 获取ETF交易数据
        trade_data = fetch_etf_trade_data(etf_code)

        # 保存ETF交易数据
        trade_saved = 0
        if trade_data is not None:
            trade_saved = save_etf_trade_data(conn, etf_code, trade_data)

        # 获取指数PE数据
        pe_data = fetch_index_pe_data(index_name)

        # 保存指数PE数据
        pe_saved = 0
        if pe_data is not None:
            pe_saved = save_index_pe_data(conn, index_name, etf_code, pe_data)

        conn.close()

        total_saved = trade_saved + pe_saved
        if total_saved > 0:
            return True, f"ETF {etf_code} 数据更新成功，共 {total_saved} 条"
        else:
            return False, f"ETF {etf_code} 没有新数据"

    except Exception as e:
        return False, f"ETF {etf_code} 处理失败: {e}"


def main():
    """主函数"""
    # 获取ETF代码列表
    if len(sys.argv) < 2:
        result = {
            "success": False,
            "message": "请提供ETF代码列表",
            "details": "用法: python fetch_daily_etf_data.py 510300,510500"
        }
        print(json.dumps(result, ensure_ascii=False))
        return

    etf_codes_str = sys.argv[1]
    etf_codes = [code.strip() for code in etf_codes_str.split(',') if code.strip()]

    if not etf_codes:
        result = {
            "success": False,
            "message": "ETF代码列表为空"
        }
        print(json.dumps(result, ensure_ascii=False))
        return

    print("="*60)
    print("每日数据更新工具")
    print(f"ETF代码列表: {etf_codes}")
    print("="*60)

    # 查询ETF与指数的映射关系
    conn = get_connection()
    cursor = conn.cursor()

    etf_index_mapping = get_etf_index_mapping(cursor, etf_codes)
    cursor.close()
    conn.close()

    if not etf_index_mapping:
        result = {
            "success": False,
            "message": "未找到ETF与指数的映射关系"
        }
        print(json.dumps(result, ensure_ascii=False))
        return

    print(f"ETF与指数映射: {etf_index_mapping}")

    # 处理每个ETF
    success_count = 0
    fail_count = 0
    results = []

    for etf_code in etf_codes:
        print(f"\n处理ETF: {etf_code}")
        print("-"*60)

        if etf_code not in etf_index_mapping:
            print(f"  跳过：未找到ETF {etf_code} 的指数映射")
            fail_count += 1
            results.append(f"ETF {etf_code}: 未找到指数映射")
            continue

        index_name = etf_index_mapping[etf_code]
        print(f"  对应指数: {index_name}")

        success, message = process_etf_data(etf_code, index_name)

        if success:
            success_count += 1
            print(f"  [成功] {message}")
        else:
            fail_count += 1
            print(f"  [失败] {message}")

        results.append(f"ETF {etf_code}: {message}")

    # 返回结果
    print("\n" + "="*60)
    print(f"数据更新完成：成功 {success_count}，失败 {fail_count}")
    print("="*60)

    result = {
        "success": fail_count == 0,
        "message": f"数据更新完成：成功 {success_count}，失败 {fail_count}",
        "successCount": success_count,
        "failCount": fail_count,
        "details": "\n".join(results)
    }

    print(json.dumps(result, ensure_ascii=False))


if __name__ == "__main__":
    main()
