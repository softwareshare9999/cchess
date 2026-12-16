package org.cchess.mobile;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Runtime UI translations. Vietnamese is the default display language; the Chinese source strings are
 * kept as the dictionary keys so every translated label has a Chinese counterpart.
 */
final class I18n {
  private static final Map<String, String> DICT = new HashMap<>();
  private static boolean chinese;

  private static void add(String zh, String vi) {
    DICT.put(zh, vi);
  }

  static boolean chinese() {
    return chinese;
  }

  static void language(boolean useChinese) {
    chinese = useChinese;
  }

  static String tr(String text) {
    if (text == null || chinese) return text;
    String translated = DICT.get(text);
    return translated == null ? text : translated;
  }

  static String f(String format, Object... args) {
    return String.format(Locale.ROOT, tr(format), args);
  }

  static CharSequence text(java.lang.CharSequence value) {
    if (value == null) return "";
    if (chinese) return value;
    String translated = DICT.get(value.toString());
    return translated == null ? value : translated;
  }

  /** Localizes exception messages that are built up in the parsing and validation layers. */
  static String errorText(String message) {
    if (message == null) return null;
    if (chinese) return message;
    String exact = DICT.get(message);
    if (exact != null) return exact;
    Matcher m = Pattern.compile("^(红|黑)([车马象士将炮卒相仕帅兵])最多只能有(\\d+)枚$").matcher(message);
    if (m.matches()) return pieceName(m.group(1), m.group(2)) + " chỉ được phép có tối đa " + m.group(3) + " quân";
    m = Pattern.compile("^(红|黑)([车马象士将炮卒相仕帅兵])必须在己方九宫内$").matcher(message);
    if (m.matches()) return pieceName(m.group(1), m.group(2)) + " phải nằm trong cung của bên mình";
    m = Pattern.compile("^(红|黑)([车马象士将炮卒相仕帅兵])只能放在己方九宫斜线的五个交点上$").matcher(message);
    if (m.matches()) return pieceName(m.group(1), m.group(2)) + " chỉ được đặt trên năm giao điểm chéo trong cung của bên mình";
    m = Pattern.compile("^(红|黑)([车马象士将炮卒相仕帅兵])不在己方的合法象位上$").matcher(message);
    if (m.matches()) return pieceName(m.group(1), m.group(2)) + " không ở vị trí hợp lệ của bên mình";
    m = Pattern.compile("^(红|黑)([车马象士将炮卒相仕帅兵])不能退到初始兵卒线后方$").matcher(message);
    if (m.matches()) return pieceName(m.group(1), m.group(2)) + " không được lùi về sau hàng tốt ban đầu";
    m = Pattern.compile("^未过河的(红|黑)([车马象士将炮卒相仕帅兵])只能在一、三、五、七、九路$").matcher(message);
    if (m.matches()) return pieceName(m.group(1), m.group(2)) + " chưa qua sông chỉ được ở các cột 1, 3, 5, 7, 9";
    m = Pattern.compile("^同一路不能有两枚未过河的(红|黑)([车马象士将炮卒相仕帅兵])$").matcher(message);
    if (m.matches()) return "Mỗi cột không được có hai " + pieceName(m.group(1), m.group(2)) + " chưa qua sông";
    m = Pattern.compile("^(红|黑)([车马象士将炮卒相仕帅兵])正被将军，请核对行棋方或调整棋子$").matcher(message);
    if (m.matches()) return pieceName(m.group(1), m.group(2)) + " đang bị chiếu tướng, hãy kiểm tra bên đi hoặc chỉnh quân";
    m = Pattern.compile("^云库：(.*)$", Pattern.DOTALL).matcher(message);
    if (m.matches()) return "Kho đám mây: " + errorText(m.group(1));
    m = Pattern.compile("^等待 (.*) 超时，请检查引擎协议$", Pattern.DOTALL).matcher(message);
    if (m.matches()) return "Hết thời gian chờ " + m.group(1) + ", hãy kiểm tra giao thức engine";
    m = Pattern.compile("^设备不支持 (.*) 引擎$", Pattern.DOTALL).matcher(message);
    if (m.matches()) {
      String abi = m.group(1);
      if ("未知架构".equals(abi)) abi = "kiến trúc không xác định";
      return "Thiết bị không hỗ trợ engine " + abi;
    }
    m = Pattern.compile("^无法解析第 (\\d+) 着：(.*)$", Pattern.DOTALL).matcher(message);
    if (m.matches()) return "Không phân tích được nước thứ " + m.group(1) + ": " + m.group(2);
    m = Pattern.compile("^无法新建「(.*)」文件夹$", Pattern.DOTALL).matcher(message);
    if (m.matches()) return "Không thể tạo thư mục «" + m.group(1) + "»";
    return message;
  }

  static String pieceName(char man) {
    if (chinese) {
      String name = com.sojourners.chess.util.XiangqiUtils.map.get(man);
      return (Character.isUpperCase(man) ? "红" : "黑") + (name == null ? String.valueOf(man) : name);
    }
    String name = pieceWord(man);
    if (name == null) return String.valueOf(man);
    return name + (Character.isUpperCase(man) ? " đỏ" : " đen");
  }

  private static String pieceName(String color, String piece) {
    String name;
    switch (piece.charAt(0)) {
      case '车':
        name = "Xe";
        break;
      case '马':
        name = "Mã";
        break;
      case '象':
      case '相':
        name = "Tượng";
        break;
      case '士':
      case '仕':
        name = "Sĩ";
        break;
      case '将':
      case '帅':
        name = "Tướng";
        break;
      case '炮':
        name = "Pháo";
        break;
      default:
        name = "Tốt";
        break;
    }
    return color.equals("红") ? name + " đỏ" : name + " đen";
  }

  /** Converts a Chinese move notation (炮二平五) to Vietnamese (Pháo 2 bình 5). */
  static String notation(String move) {
    if (move == null || chinese || move.isEmpty()) return move;
    int at = 0;
    String prefix = null;
    char first = move.charAt(0);
    if (move.length() > 1 && (isPrefix(first) || numeral(first) != null)) {
      prefix = String.valueOf(first);
      at = 1;
    }
    if (at >= move.length()) return move;
    String piece = pieceWord(move.charAt(at));
    if (piece == null) return move;
    at++;
    String file = null;
    if (at < move.length() && numeral(move.charAt(at)) != null) {
      file = numeral(move.charAt(at));
      at++;
    }
    if (at >= move.length()) return move;
    String action = actionWord(move.charAt(at));
    if (action == null) return move;
    at++;
    if (at >= move.length()) return move;
    String target = numeral(move.charAt(at));
    if (target == null) return move;
    StringBuilder out = new StringBuilder(piece);
    if (prefix != null) {
      String word = prefixWord(prefix);
      out.append(' ').append(word);
    } else if (file != null) {
      out.append(' ').append(file);
    }
    out.append(' ').append(action).append(' ').append(target);
    return out.toString();
  }

  private static boolean isPrefix(char c) {
    return c == '前' || c == '后' || c == '中';
  }

  private static String prefixWord(String c) {
    switch (c.charAt(0)) {
      case '前':
        return "trước";
      case '后':
      case '後':
        return "sau";
      case '中':
        return "giữa";
      default:
        String number = numeral(c.charAt(0));
        return number == null ? c : number;
    }
  }

  private static String actionWord(char c) {
    switch (c) {
      case '平':
        return "bình";
      case '进':
      case '進':
        return "tấn";
      case '退':
        return "thoái";
      default:
        return null;
    }
  }

  private static String pieceWord(char c) {
    switch (c) {
      case '车':
      case '車':
      case '俥':
        return "Xe";
      case '马':
      case '馬':
      case '傌':
        return "Mã";
      case '象':
      case '相':
        return "Tượng";
      case '士':
      case '仕':
        return "Sĩ";
      case '将':
      case '將':
      case '帅':
      case '帥':
        return "Tướng";
      case '炮':
      case '砲':
      case '包':
        return "Pháo";
      case '卒':
      case '兵':
        return "Tốt";
      default:
        return null;
    }
  }

  private static String numeral(char c) {
    switch (c) {
      case '一':
        return "1";
      case '二':
        return "2";
      case '三':
        return "3";
      case '四':
        return "4";
      case '五':
        return "5";
      case '六':
        return "6";
      case '七':
        return "7";
      case '八':
        return "8";
      case '九':
        return "9";
      default:
        if (c >= '１' && c <= '９') return String.valueOf((char) ('1' + c - '１'));
        if (c >= '1' && c <= '9') return String.valueOf(c);
        return null;
    }
  }

  static {
    // Drawer, tabs and mode
    add("我的棋谱", "Kỳ phổ của tôi");
    add("棋谱管理", "Quản lý kỳ phổ");
    add("引擎管理", "Quản lý engine");
    add("开局库", "Kho khai cuộc");
    add("图片工具", "Công cụ hình ảnh");
    add("从剪贴板识别棋盘图片", "Nhận dạng bàn cờ từ clipboard");
    add("复制局面图片", "Sao chép ảnh thế cờ");
    add("导出棋盘 PNG", "Xuất bàn cờ PNG");
    add("导入 FEN", "Nhập FEN");
    add("局面与行棋方", "Thế cờ và bên đi");
    add("外观与布局", "Giao diện & bố cục");
    add("使用说明与版本", "Hướng dẫn & phiên bản");
    add("对弈方式", "Chế độ chơi");
    add("我执红 · 引擎执黑", "Tôi cầm đỏ · Engine cầm đen");
    add("我执黑 · 引擎执红", "Tôi cầm đen · Engine cầm đỏ");
    add("双方手动 · 同机双人", "Hai người · cùng máy");
    add("双方均由引擎走棋", "Cả hai bên do engine đi");
    add("持续分析当前局面", "Phân tích liên tục thế cờ hiện tại");
    add("暂停引擎与播放", "Tạm dừng engine và phát lại");
    add("立即出招", "Đi ngay");
    add("换一招", "Đổi nước khác");
    add("换招", "Đổi nước");
    add("红", "Đỏ");
    add("黑", "Đen");
    add("人执红", "Người cầm đỏ");
    add("人执黑", "Người cầm đen");
    add("机机对弈", "Máy đấu máy");
    add("双方手动", "Hai bên tự đi");
    add("分析", "Phân tích");
    add("导航", "Điều hướng");
    add("精简", "Gọn");
    add("标准", "Chuẩn");
    add("面板", "bảng");
    add("%s面板", "Bảng %s");

    // Board toolbar
    add("首局", "Đầu ván");
    add("末局", "Cuối ván");
    add("播放", "Phát");
    add("暂停", "Tạm dừng");
    add("导入FEN", "Nhập FEN");
    add("复制FEN", "Sao chép FEN");
    add("打开", "Mở");
    add("悔棋", "Đi lại");
    add("更多", "Thêm");
    add("收起", "Thu gọn");
    add("上一步", "Lùi");
    add("下一步", "Tiến");
    add("摆子", "Xếp quân");
    add("存谱", "Lưu phổ");
    add("换先", "Đổi bên");
    add("识图", "Nhận dạng");
    add("主局", "Ván chính");
    add("菜单", "Menu");
    add("新局", "Ván mới");
    add("红方", "Đỏ");
    add("黑方", "Đen");
    add("翻转", "Lật bàn");
    add("初始", "Ban đầu");
    add("清空", "Xóa hết");
    add("撤销", "Hoàn tác");
    add("反转", "Đảo");
    add("工具", "Công cụ");

    // Tool descriptions
    add("跳到开始局面", "Nhảy về thế cờ ban đầu");
    add("播放或暂停当前线路", "Phát hoặc tạm dừng dòng hiện tại");
    add("跳到线路末着", "Nhảy tới nước cuối của dòng");
    add("输入或粘贴局面 FEN", "Nhập hoặc dán FEN thế cờ");
    add("复制当前局面 FEN", "Sao chép FEN thế cờ hiện tại");
    add("打开棋谱文件", "Mở tệp kỳ phổ");
    add("悔回自己的上一手", "Đi lại nước vừa đi");
    add("展开或收起棋谱工具", "Mở hoặc thu gọn công cụ kỳ phổ");
    add("上一着，长按悔棋", "Nước trước, giữ để đi lại");
    add("下一着，长按选择变招", "Nước sau, giữ để chọn biến hóa");
    add("编辑棋盘局面", "Chỉnh thế cờ trên bàn");
    add("保存当前棋谱", "Lưu kỳ phổ hiện tại");
    add("交换当前局面行棋方", "Đổi bên đi của thế cờ hiện tại");
    add("从系统相册选择棋盘图片", "Chọn ảnh bàn cờ từ thư viện");
    add("返回主局", "Quay lại ván chính");
    add("打开功能菜单", "Mở menu chức năng");
    add("新建棋局", "Tạo ván mới");
    add("引擎执红，点按切换", "Engine cầm đỏ, chạm để chuyển");
    add("引擎执黑，点按切换", "Engine cầm đen, chạm để chuyển");
    add("开始或停止持续分析", "Bắt đầu hoặc dừng phân tích liên tục");
    add("翻转棋盘视角", "Lật góc nhìn bàn cờ");
    add("恢复初始局面", "Khôi phục thế cờ ban đầu");
    add("清空所有棋子", "Xóa toàn bộ quân");
    add("撤销上一次摆局修改", "Hoàn tác lần chỉnh thế cờ trước");
    add("反转棋盘视角", "Đảo góc nhìn bàn cờ");
    add("更多摆局工具", "Thêm công cụ xếp quân");

    // Record menu
    add("棋谱", "Kỳ phổ");
    add("新建棋谱", "Tạo kỳ phổ mới");
    add("保存", "Lưu");
    add("另存为", "Lưu thành");
    add("棋谱目录", "Thư mục kỳ phổ");
    add("更改默认存谱目录", "Đổi thư mục lưu mặc định");
    add("复制当前线路文本", "Sao chép văn bản dòng hiện tại");
    add("粘贴文本棋谱", "Dán kỳ phổ văn bản");
    add("比赛信息", "Thông tin ván đấu");
    add("当前着注解", "Ghi chú nước hiện tại");
    add("变招与顺序", "Biến hóa & thứ tự");
    add("删除当前着及后续", "Xóa nước hiện tại và phần sau");
    add("播放当前线路", "Phát dòng hiện tại");
    add("给当前线路打分", "Chấm điểm dòng hiện tại");
    add("棋谱设置", "Cài đặt kỳ phổ");
    add("粘贴棋谱", "Dán kỳ phổ");
    add("PGN 或中文着法", "PGN hoặc ký hiệu nước đi");
    add("棋步", "Nước đi");
    add("添加或修改注解", "Thêm hoặc sửa ghi chú");
    add("选择或整理后续变招", "Chọn hoặc sắp xếp biến hóa");
    add("从这里推演", "Nghiên cứu từ đây");
    add("棋步注解", "Ghi chú nước đi");
    add("当前局面", "Thế cờ hiện tại");
    add("比赛名", "Tên ván đấu");
    add("地点", "Địa điểm");
    add("日期", "Ngày");
    add("红方棋手", "Kỳ thủ đỏ");
    add("黑方棋手", "Kỳ thủ đen");
    add("这里尚无后续着法；回到分岔处走另一着即可添加变招", "Chưa có nước tiếp theo; quay lại điểm rẽ và đi nước khác để thêm biến hóa");
    add("后续变招", "Biến hóa tiếp theo");
    add("进入此变化", "Vào biến hóa này");
    add("上移", "Chuyển lên");
    add("下移", "Chuyển xuống");
    add("删除此变化及后续", "Xóa biến hóa này và phần sau");
    add("删除变化", "Xóa biến hóa");
    add("删除这条变化及其所有后续着法？", "Xóa biến hóa này và toàn bộ nước sau?");
    add("已到边界", "Đã đến giới hạn");
    add("当前位于开始局面", "Đang ở thế cờ ban đầu");
    add("删除棋步", "Xóa nước đi");
    add("删除当前着及其全部后续变化？", "Xóa nước hiện tại và toàn bộ biến hóa sau?");
    add("开始局面", "Thế cờ ban đầu");
    add("自动保存当前棋谱", "Tự động lưu kỳ phổ hiện tại");
    add("新棋谱默认自动保存", "Tự động lưu kỳ phổ mới");
    add("关闭", "Tắt");
    add("额外自动备份格式", "Định dạng sao lưu tự động thêm");
    add("播放步时（毫秒）", "Thời gian mỗi nước khi phát (ms)");
    add("打分步时（毫秒）", "Thời gian mỗi nước khi chấm điểm (ms)");
    add("注解字号", "Cỡ chữ ghi chú");
    add("在棋盘上显示分支棋步", "Hiển thị nước rẽ nhánh trên bàn cờ");
    add("注解", "Ghi chú");
    add("变招 %d", "Biến hóa %d");
    add("打分", "Chấm điểm");
    add("停止打分", "Dừng chấm điểm");
    add("逐着打分", "Chấm từng nước");
    add("局势图", "Biểu đồ thế trận");
    add("返回棋步", "Quay lại nước đi");
    add("棋谱评分已保存", "Đã lưu điểm kỳ phổ");
    add("初始局面", "Thế cờ ban đầu");
    add("棋谱中尚无着法", "Kỳ phổ chưa có nước đi");
    add("先计算或走出一着，再选择换招", "Hãy tính hoặc đi một nước rồi chọn đổi nước");
    add("没有其他合法着法", "Không còn nước hợp lệ khác");
    add("等待添加引擎", "Đang chờ thêm engine");
    add("请先在「引擎管理」中添加引擎", "Vui lòng thêm engine trong «Quản lý engine» trước");
    add("正在由引擎行棋，可在对弈方式中暂停", "Engine đang đi, có thể tạm dừng trong Chế độ chơi");
    add("不能送将", "Không được để mất tướng");
    add("引擎结束搜索：%s", "Engine kết thúc tìm kiếm: %s");
    add("%s胜 · %s", "%s thắng · %s");
    add("将死", "chiếu bí");
    add("困毙", "hết nước");
    add("%s方杀%d步", "%s chiếu bí sau %d nước");
    add("%s方被杀%d步", "%s bị chiếu bí sau %d nước");
    add("%s优%d", "%s ưu %d");
    add("%s行棋", "%s đi quân");
    add("%s应将", "%s bị chiếu");
    add("推演 · ", "Nghiên cứu · ");
    add("  ·  计算中", " · Đang tính");
    add("  ·  已暂停", " · Tạm dừng");
    add("%s  ·  第 %d 回合", "%s  ·  Hiệp %d");
    add("深度 %d   ", "Độ sâu %d   ");
    add("已复制%s", "Đã sao chép %s");
    add("保存棋谱失败：%s", "Lưu kỳ phổ thất bại: %s");

    // Navigation / study
    add("返回并保留主棋谱", "Quay lại và giữ kỳ phổ chính");
    add("将当前推演线路写入主棋谱", "Ghi dòng nghiên cứu vào kỳ phổ chính");
    add("橙框待核对 · %d 格", "Khung cam cần kiểm tra · %d ô");
    add("行棋方", "Bên đi");
    add("红先走", "Đỏ đi trước");
    add("黑先走", "Đen đi trước");
    add("识图草稿 · 请核对", "Bản nháp nhận dạng · hãy kiểm tra");
    add("编辑局面", "Chỉnh thế cờ");
    add("完成", "Xong");
    add("取消", "Hủy");
    add("摆放%s", "Đặt %s");
    add("清空棋盘", "Xóa bàn cờ");
    add("左右镜像", "Lật trái phải");
    add("红黑互换", "Đổi đỏ đen");
    add("翻转视角", "Lật góc nhìn");
    add("重新从图片识别", "Nhận dạng lại từ ảnh");
    add("摆局工具", "Công cụ xếp quân");

    // Analysis panel
    add("点此导入皮卡鱼棋力权重", "Chạm để nhập trọng số sức mạnh Pikafish");
    add("点此恢复内置权重或重新导入", "Chạm để khôi phục trọng số có sẵn hoặc nhập lại");
    add(
        "依次点起点和落点，或直接拖动走棋。再点起点可取消。",
        "Chạm lần lượt vào ô đi và ô đến, hoặc kéo quân. Chạm lại ô đi để hủy.");
    add("正在计算推荐着法…", "Đang tính nước đề xuất…");
    add("上一着  %s", "Nước trước  %s");
    add("线路%d  ", "Biến %d  ");
    add("线路%d", "Biến %d");
    add("深度%d", "Độ sâu %d");
    add("时间%05.2f秒", "Thời gian %05.2f giây");
    add("深度:%d 分数:", "Độ sâu:%d Điểm:");
    add(" NPS:%s 时间:%.2f秒", " NPS:%s Thời gian:%.2f giây");
    add("分析线路 %d，%s", "Biến phân tích %d, %s");
    add("%s第%d着 %s", "%s nước %d  %s");

    // Book panel
    add("导入本地库", "Nhập kho cục bộ");
    add("库招设置", "Cài đặt kho khai cuộc");
    add("本地库管理", "Quản lý kho cục bộ");
    add("招法", "Nước");
    add("胜率", "Tỷ lệ thắng");
    add("分数", "Điểm");
    add("尚未添加本地开局库", "Chưa thêm kho khai cuộc cục bộ");
    add("当前局面暂无库招", "Thế cờ hiện tại chưa có nước trong kho");
    add("     胜 %d  和 %d  负 %d", "     Thắng %d  Hòa %d  Thua %d");
    add("云库", "Kho đám mây");
    add("云库：%s", "Kho đám mây: %s");

    // Engine management
    add("添加引擎", "Thêm engine");
    add("当前还没有引擎", "Chưa có engine nào");
    add("配置", "Cấu hình");
    add("删除", "Xóa");
    add("，当前引擎", ", engine hiện tại");
    add("，点按启用", ", chạm để bật");
    add("从文件添加安卓引擎", "Thêm engine Android từ tệp");
    add("添加已安装的象棋引擎", "Thêm engine đã cài đặt");
    add("恢复内置皮卡鱼", "Khôi phục Pikafish tích hợp");
    add("添加安卓象棋引擎", "Thêm engine cờ tướng Android");
    add("尚未找到已安装的 Open Exchange 象棋引擎。如果下载了独立的安卓引擎文件，可以返回选择「从文件添加安卓引擎」。", "Chưa tìm thấy engine cờ tướng Open Exchange đã cài. Nếu đã tải tệp engine Android riêng, hãy quay lại và chọn «Thêm engine Android từ tệp».");
    add("已安装的引擎", "Engine đã cài đặt");
    add("显示名称", "Tên hiển thị");
    add("通信协议", "Giao thức truyền");
    add("引擎名称", "Tên engine");
    add("请输入引擎名称", "Vui lòng nhập tên engine");
    add("已连接 %s", "Đã kết nối %s");
    add("安装未完成，原引擎配置仍可使用", "Cài đặt chưa xong, cấu hình engine cũ vẫn dùng được");
    add("引擎授权未完成", "Chưa hoàn tất cấp quyền engine");
    add("删除引擎", "Xóa engine");
    add("确定从列表中删除「%s」及其配置？", "Xóa «%s» và cấu hình của nó khỏi danh sách?");
    add("配置 · %s", "Cấu hình · %s");
    add("从皮卡鱼官方 2026-09-06 发布包解压 pikafish.nnue，再选择该文件。个人非商业使用适用官方权重许可。", "Giải nén pikafish.nnue từ gói phát hành chính thức Pikafish 2026-09-06, rồi chọn tệp đó. Dùng cá nhân phi thương mại theo giấy phép trọng số chính thức.");
    add("前往皮卡鱼官方下载页", "Đến trang tải Pikafish chính thức");
    add("搜索限制", "Giới hạn tìm kiếm");
    add("固定时间", "Thời gian cố định");
    add("固定深度", "Độ sâu cố định");
    add("固定节点数", "Số nút cố định");
    add("每着计算时间（毫秒）", "Thời gian tính mỗi nước (ms)");
    add("深度", "Độ sâu");
    add("节点数", "Số nút");
    add("CPU 线程", "Luồng CPU");
    add("哈希表（MB）", "Bảng băm (MB)");
    add("同时显示的变化线路", "Số biến hóa hiển thị cùng lúc");
    add("引擎出招延迟下限（毫秒）", "Độ trễ tối thiểu của engine (ms)");
    add("延迟上限（毫秒）", "Độ trễ tối đa (ms)");
    add("自定义选项（每行 名称=值）", "Tùy chọn riêng (mỗi dòng Tên=Giá trị)");
    add("查看引擎报告的选项", "Xem tùy chọn engine báo cáo");
    add("导入引擎权重文件", "Nhập tệp trọng số engine");
    add("选项应为 名称=值", "Tùy chọn phải có dạng Tên=Giá trị");
    add("引擎选项", "Tùy chọn engine");
    add("此引擎未报告额外选项", "Engine này không báo cáo tùy chọn thêm");
    add("正在准备本地引擎包", "Đang chuẩn bị gói engine cục bộ");
    add("正在导入引擎权重", "Đang nhập trọng số engine");
    add("权重文件为空", "Tệp trọng số trống");
    add("已更新「%s」的权重文件", "Đã cập nhật tệp trọng số của «%s»");
    add("系统安装器会请你确认安装或更新「cchess 本地引擎库」。只选择你信任的安卓引擎文件。", "Trình cài đặt hệ thống sẽ hỏi xác nhận cài hoặc cập nhật «Thư viện engine cục bộ cchess». Chỉ chọn tệp engine Android bạn tin cậy.");
    add("本地引擎库", "Thư viện engine cục bộ");
    add("请输入名称", "Vui lòng nhập tên");
    add("导入皮卡鱼棋力权重", "Nhập trọng số sức mạnh Pikafish");
    add("引擎已安装。从皮卡鱼官方 2026-09-06 发布包中解压 pikafish.nnue，然后选择该文件。导入一次后，即可离线对弈和分析。", "Engine đã cài. Hãy giải nén pikafish.nnue từ gói phát hành chính thức Pikafish 2026-09-06 rồi chọn tệp đó. Sau khi nhập một lần, có thể chơi và phân tích ngoại tuyến.");
    add("选择权重文件", "Chọn tệp trọng số");
    add("官方下载", "Tải chính thức");
    add("稍后", "Để sau");
    add("皮卡鱼", "Pikafish");
    add("引擎", "Engine");

    // Book settings
    add("库招与云库设置", "Cài đặt kho khai cuộc & kho đám mây");
    add("对弈时优先走库招", "Ưu tiên nước trong kho khi chơi");
    add("启用云库查询", "Bật tra cứu kho đám mây");
    add("云库仅用残局库招", "Kho đám mây chỉ dùng nước tàn cuộc");
    add("优先使用本地库", "Ưu tiên kho cục bộ");
    add("云库地址", "Địa chỉ kho đám mây");
    add("云库超时（毫秒）", "Thời gian chờ kho đám mây (ms)");
    add("脱谱回合数", "Số hiệp rời kho");
    add("库招策略", "Chiến lược kho");
    add("最高分", "Điểm cao nhất");
    add("最高胜率", "Tỷ lệ thắng cao nhất");
    add("正分随机", "Ngẫu nhiên điểm dương");
    add("完全随机", "Hoàn toàn ngẫu nhiên");
    add("库招延迟下限（毫秒）", "Độ trễ tối thiểu kho (ms)");
    add("请输入完整的云库地址", "Vui lòng nhập đầy đủ địa chỉ kho đám mây");
    add("添加 XQB、OBK 或 pfBook", "Thêm XQB, OBK hoặc pfBook");
    add("本地库 · 按优先级排列", "Kho cục bộ · theo thứ tự ưu tiên");
    add("从列表移除", "Xóa khỏi danh sách");
    add("移除本地库", "Xóa kho cục bộ");
    add("移除应用内的开局库副本？", "Xóa bản sao kho khai cuộc trong ứng dụng?");
    add("支持 XQB、OBK、pfBook", "Hỗ trợ XQB, OBK, pfBook");
    add("云库地址需使用 HTTP 或 HTTPS", "Địa chỉ kho đám mây phải dùng HTTP hoặc HTTPS");
    add("正在导入本地开局库", "Đang nhập kho khai cuộc cục bộ");
    add("已添加 %s", "Đã thêm %s");

    // Appearance
    add("棋盘", "Bàn cờ");
    add("棋子", "Quân cờ");
    add("箭头配色与棋子阴影", "Màu mũi tên & bóng quân");
    add("，已选", ", đã chọn");
    add("语言", "Ngôn ngữ");
    add("返回", "Quay lại");
    add("显示棋步提示箭头", "Hiển thị mũi tên gợi ý nước đi");
    add("每方提示几招", "Số nước gợi ý mỗi bên");
    add("每方提示几招（1–%d）", "Số nước gợi ý mỗi bên (1–%d)");
    add("红黑各自从 1 编号。设为 3 时，每条线路红方最多显示 3 招，黑方也最多显示 3 招。", "Đỏ và đen đánh số từ 1. Khi đặt 3, mỗi dòng tối đa 3 nước cho đỏ và 3 nước cho đen.");
    add("显示箭头序号", "Hiển thị số thứ tự mũi tên");
    add("显示棋子阴影", "Hiển thị bóng quân cờ");
    add("当前行棋方", "Bên đang đi");
    add("对方应招", "Nước đáp của đối phương");
    add("棋谱分支", "Nhánh kỳ phổ");
    add(" · 颜色 #RRGGBB", " · Màu #RRGGBB");
    add(" · 序号颜色", " · Màu số thứ tự");
    add(" · 不透明度 %", " · Độ mờ %");
    add("恢复默认", "Khôi phục mặc định");
    add("恢复默认%s", "Khôi phục mặc định: %s");
    add("阴影角度（度）", "Góc bóng (độ)");
    add("阴影长度 %", "Chiều dài bóng %");
    add("阴影大小 %", "Kích thước bóng %");
    add("恢复默认阴影", "Khôi phục bóng mặc định");
    add("请输入六位十六进制颜色，以 # 开头", "Vui lòng nhập màu hex 6 chữ số bắt đầu bằng #");
    add("箭头粗细", "Độ đậm mũi tên");
    add("箭头粗细  %d%%", "Độ đậm mũi tên  %d%%");
    add("当前行棋方箭头预览", "Xem trước mũi tên bên đang đi");
    add("榉木", "Gỗ sồi");
    add("胡桃木", "Gỗ óc chó");
    add("青玉", "Ngọc xanh");
    add("宣纸", "Giấy tuyên");
    add("黛蓝描金", "Xanh mực viền vàng");
    add("素木", "Gỗ mộc");
    add("红黑", "Đỏ đen");
    add("白瓷", "Sứ trắng");
    add("乌木朱漆", "Gỗ mun sơn đỏ");
    add("玛瑙翡翠", "Mã não phỉ thúy");
    add("古铜", "Đồng cổ");
    add("原版默认", "Mặc định gốc");
    add("自定义-", "Tùy chỉnh-");

    // Help
    add("手机操作说明", "Hướng dẫn dùng điện thoại");
    add("桌面版使用手册", "Sách hướng dẫn bản desktop");
    add("原项目及版本更新", "Dự án gốc & cập nhật phiên bản");
    add("开源许可与权重说明", "Giấy phép nguồn mở & trọng số");
    add("手机操作", "Thao tác trên điện thoại");
    add("点选棋子和落点即可走棋，也可拖动。顶部「红方」「黑方」独立切换引擎执子，亮起表示该方由电脑走。长按其中一个可选择对弈方式。底部「更多」可悔棋、播放或打开棋谱。\n\n"
        + "点「识图」可从系统相册选择棋局图片；核对棋子、设置先手后点「完成」。回到旧棋步再走另一着会保存为变招。推演棋盘可单独使用，返回时可选择将推演线路写入主谱。\n\n"
        + "本地对弈与图片识别可在飞行模式使用。云库在启用后向所选服务发送局面。",
        "Chạm quân và điểm đến để đi, hoặc kéo thả. Hai nút «Đỏ» «Đen» ở trên bật/tắt engine cho từng bên; sáng nghĩa là bên đó do máy đi. Giữ một nút để chọn chế độ chơi. «Thêm» ở dưới cho phép đi lại, phát lại hoặc mở kỳ phổ.\n\n"
        + "Chạm «Nhận dạng» để chọn ảnh ván cờ từ thư viện; kiểm tra quân, đặt bên đi trước rồi chạm «Xong». Quay về nước cũ và đi nước khác sẽ lưu thành biến hóa. Bàn nghiên cứu dùng độc lập; khi quay lại có thể chọn ghi dòng nghiên cứu vào kỳ phổ chính.\n\n"
        + "Chơi cục bộ và nhận dạng ảnh dùng được ở chế độ máy bay. Khi bật kho đám mây, thế cờ sẽ được gửi tới dịch vụ đã chọn.");
    add("开源许可", "Giấy phép nguồn mở");
    add("本项目移植自 sojourners 的 TCHESS V2.0。移植代码和皮卡鱼引擎采用 GPLv3。引擎对应版本为 2026-09-06。棋力权重由用户从皮卡鱼官方获取，商业使用须另获授权。象棋识图模型标注 AGPLv3，ONNX Runtime 采用 MIT 许可。源码与第三方声明见 github.com/gaoqiangks/cchess。",
        "Dự án này được chuyển từ TCHESS V2.0 của sojourners. Mã chuyển và engine Pikafish dùng GPLv3. Phiên bản engine tương ứng là 2026-09-06. Trọng số sức mạnh do người dùng lấy từ Pikafish chính thức; dùng thương mại cần xin phép riêng. Mô hình nhận dạng cờ tướng theo AGPLv3, ONNX Runtime theo giấy phép MIT. Mã nguồn và khai báo bên thứ ba tại github.com/gaoqiangks/cchess.");
    add("操作未完成", "Thao tác chưa hoàn tất");
    add("确定", "Đồng ý");
    add("好", "OK");

    // File / dialogs
    add("无法打开系统相册", "Không mở được thư viện ảnh");
    add("请启用系统相册，或在相册中选中棋局图片，点「分享」并选择 cchess。", "Hãy bật thư viện ảnh, hoặc chọn ảnh ván cờ trong thư viện rồi chạm «Chia sẻ» và chọn cchess.");
    add("无法浏览文件", "Không duyệt được tệp");
    add("请检查系统文件选择器是否已启用。", "Hãy kiểm tra trình chọn tệp hệ thống đã được bật chưa.");
    add("未取得文件夹的读写权限，请选择可写入的文件夹。", "Chưa có quyền đọc/ghi thư mục, hãy chọn thư mục có thể ghi.");
    add("正在打开棋谱目录", "Đang mở thư mục kỳ phổ");
    add("已设置默认存谱目录", "Đã đặt thư mục lưu mặc định");
    add("正在读取棋谱", "Đang đọc kỳ phổ");
    add("正在读取目录", "Đang đọc thư mục");
    add("正在本机识别棋盘", "Đang nhận dạng bàn cờ trên máy");
    add("正在导入棋盘皮肤", "Đang nhập giao diện bàn cờ");
    add("另存为棋谱", "Lưu kỳ phổ thành");
    add("TXQ · 完整棋谱树和评分", "TXQ · toàn bộ cây kỳ phổ và điểm");
    add("PGN · 当前线路文本", "PGN · văn bản dòng hiện tại");
    add("XQF · 象棋演播室", "XQF · Xiangqi Studio");
    add("CBR · 象棋桥", "CBR · Xiangqi Bridge");
    add("保存位置已不可用。请再次选择默认存谱文件夹。", "Vị trí lưu không còn dùng được. Hãy chọn lại thư mục lưu mặc định.");
    add("所选位置已有同名文件，请选择其他文件夹。", "Vị trí đã có tệp trùng tên, hãy chọn thư mục khác.");
    add("无法新建「%s」文件夹", "Không thể tạo thư mục «%s»");
    add("不能写入所选文件", "Không thể ghi vào tệp đã chọn");
    add("不能在默认目录中新建棋谱", "Không thể tạo kỳ phổ trong thư mục mặc định");
    add("待保存的棋谱已失效，请再保存一次", "Kỳ phổ chờ lưu đã hết hiệu lực, hãy lưu lại");
    add("已存入默认目录：%s", "Đã lưu vào thư mục mặc định: %s");
    add("已导出 %s", "Đã xuất %s");
    add("自动保存失败：%s", "Tự động lưu thất bại: %s");
    add("默认目录暂时无法写入，已存到应用内的「我的棋谱」", "Tạm thời không ghi được thư mục mặc định, đã lưu vào «Kỳ phổ của tôi» trong ứng dụng");
    add("未识别到棋谱着法", "Không nhận ra nước đi trong kỳ phổ");
    add("选择要打开的棋盘", "Chọn bàn cờ cần mở");
    add("左侧棋盘", "Bàn bên trái");
    add("右侧棋盘", "Bàn bên phải");
    add("上方棋盘", "Bàn phía trên");
    add("下方棋盘", "Bàn phía dưới");
    add("棋盘旁有勘误", "Có đính chính bên cạnh bàn cờ");
    add("采用书中勘误", "Dùng đính chính trong sách");
    add("查看原印棋盘", "Xem bàn in gốc");
    add("未识别出合法局面。%s", "Chưa nhận ra thế cờ hợp lệ. %s");
    add("手动补子", "Tự bổ sung quân");
    add("不支持的图片", "Ảnh không được hỗ trợ");
    add("不能写入图片", "Không thể ghi ảnh");
    add("无法编码图片", "Không thể mã hóa ảnh");
    add("局面图片已保存", "Đã lưu ảnh thế cờ");
    add("局面图片已复制", "Đã sao chép ảnh thế cờ");
    add("剪贴板中没有图片", "Clipboard không có ảnh");
    add("无法读取所选文件夹", "Không đọc được thư mục đã chọn");
    add("无法读取所选文件", "Không đọc được tệp đã chọn");
    add("浏览文件", "Duyệt tệp");
    add("还没有保存的棋谱。点棋盘下方的「存谱」即可加入。", "Chưa có kỳ phổ nào được lưu. Chạm «Lưu phổ» dưới bàn cờ để thêm.");
    add("关闭此棋谱自动保存", "Tắt tự động lưu kỳ phổ này");
    add("开启此棋谱自动保存", "Bật tự động lưu kỳ phổ này");
    add("默认存谱目录", "Thư mục lưu mặc định");
    add("自动保存的棋谱", "Kỳ phổ tự động lưu");
    add("浏览已选目录", "Duyệt thư mục đã chọn");
    add("选择手机上的棋谱目录", "Chọn thư mục kỳ phổ trên máy");
    add("自动保存", "Tự động lưu");
    add("这个目录没有棋谱", "Thư mục này không có kỳ phổ");
    add("重命名", "Đổi tên");
    add("重命名失败", "Đổi tên thất bại");
    add("删除棋谱", "Xóa kỳ phổ");
    add("删除失败", "Xóa thất bại");
    add("确定删除 %s？", "Xóa %s?");
    add("文件名", "Tên tệp");
    add("请保留原扩展名", "Hãy giữ nguyên phần mở rộng");
    add("皮肤图片尺寸异常", "Kích thước ảnh giao diện bất thường");
    add("所选目录缺少 board.png", "Thư mục đã chọn thiếu board.png");
    add("皮肤已启用", "Đã bật giao diện");

    // Validation messages
    add("FEN 为空", "FEN trống");
    add("FEN 应有十行", "FEN phải có mười hàng");
    add("FEN 含未知棋子或行宽错误", "FEN có quân lạ hoặc độ rộng hàng sai");
    add("FEN 每行应有九路", "Mỗi hàng FEN phải có chín cột");
    add("FEN 行棋方应为 w 或 b", "Bên đi trong FEN phải là w hoặc b");
    add("棋盘上有无法识别的棋子", "Trên bàn có quân không nhận dạng được");
    add("请摆上红帅和黑将", "Hãy đặt Tướng đỏ và Tướng đen");
    add("缺少红帅，请摆上红帅", "Thiếu Tướng đỏ, hãy đặt Tướng đỏ");
    add("缺少黑将，请摆上黑将", "Thiếu Tướng đen, hãy đặt Tướng đen");
    add("缺少红帅和黑将", "Thiếu Tướng đỏ và Tướng đen");
    add("缺少红帅", "Thiếu Tướng đỏ");
    add("缺少黑将", "Thiếu Tướng đen");
    add("将帅不能在同一路上直接照面", "Hai Tướng không được đối mặt trực tiếp trên cùng cột");
    add("有些交点未能确认", "Một số giao điểm chưa xác định được");
    add("请输入 %d 至 %d", "Vui lòng nhập từ %d đến %d");
    add("请输入 %s", "Vui lòng nhập %s");
    add("请检查数值范围", "Hãy kiểm tra phạm vi số");
    add("无有效棋谱", "Kỳ phổ không hợp lệ");
    add("棋谱文件过大", "Tệp kỳ phổ quá lớn");
    add("棋谱格式错误", "Sai định dạng kỳ phổ");
    add("棋谱树损坏", "Cây kỳ phổ bị hỏng");
    add("棋谱含无法解析的着法", "Kỳ phổ có nước đi không phân tích được");
    add("棋谱写入失败", "Ghi kỳ phổ thất bại");
    add("文件超过支持的大小", "Tệp vượt quá kích thước hỗ trợ");
    add("请选择 TXQ、PGN、XQF 或 CBR 棋谱", "Hãy chọn kỳ phổ TXQ, PGN, XQF hoặc CBR");
    add("变招缺少分岔点", "Biến hóa thiếu điểm rẽ");
    add("变招括号不匹配", "Ngoặc biến hóa không khớp");
    add("棋谱过大", "Kỳ phổ quá lớn");
    add("CBR 注解不完整", "Ghi chú CBR không đầy đủ");
    add("CBR 注解长度异常", "Độ dài ghi chú CBR bất thường");
    add("XQF 注解长度异常", "Độ dài ghi chú XQF bất thường");
    add("未知棋谱数据类型", "Kiểu dữ liệu kỳ phổ không xác định");
    add("不支持代理类型", "Không hỗ trợ kiểu proxy");
    add("无法读取 TXQ", "Không đọc được TXQ");
    add("内置模型不完整", "Mô hình tích hợp không đầy đủ");
    add("识别模型输出格式异常", "Định dạng đầu ra của mô hình nhận dạng bất thường");
    add("RakuXQ 识别模型输出格式异常", "Định dạng đầu ra mô hình nhận dạng RakuXQ bất thường");
    add("RakuXQ 识别模型返回无效数值", "Mô hình nhận dạng RakuXQ trả về giá trị không hợp lệ");
    add("未找到完整棋盘，请选择含完整棋盘的清晰图片", "Không tìm thấy bàn cờ đầy đủ, hãy chọn ảnh rõ có bàn cờ đầy đủ");
    add("棋盘区域太小", "Vùng bàn cờ quá nhỏ");
    add("没有找到可辨认的象棋局面，请选择含完整棋盘的清晰图片", "Không tìm thấy thế cờ có thể nhận ra, hãy chọn ảnh rõ có bàn cờ đầy đủ");
    add("图片中有多个棋盘，请裁剪想识别的棋盘后再试", "Ảnh có nhiều bàn cờ, hãy cắt đúng bàn cần nhận dạng rồi thử lại");
    add("已安装的引擎库格式不兼容", "Định dạng thư viện engine đã cài không tương thích");
    add("未找到已安装的本地引擎库", "Không tìm thấy thư viện engine cục bộ đã cài");
    add("引擎索引损坏", "Chỉ mục engine bị hỏng");
    add("系统未安装当前架构的引擎文件", "Hệ thống chưa cài tệp engine cho kiến trúc hiện tại");
    add("请选择具有程序入口的 64 位安卓 ELF 引擎", "Hãy chọn engine ELF Android 64-bit có điểm vào chương trình");
    add("未知架构", "Kiến trúc không xác định");
    add("引擎库索引异常", "Chỉ mục thư viện engine bất thường");
    add("此引擎未安装，或不兼容设备架构", "Engine này chưa cài hoặc không tương thích kiến trúc thiết bị");
    add("引擎已关闭", "Engine đã đóng");
    add("引擎启动失败，请检查协议和架构", "Khởi động engine thất bại, hãy kiểm tra giao thức và kiến trúc");
    add("引擎未响应停止指令", "Engine không phản hồi lệnh dừng");
    add("引擎进程已退出", "Tiến trình engine đã thoát");
    add("验证权重超时，请重试", "Xác minh trọng số quá lâu, hãy thử lại");
    add("皮卡鱼无法使用这个文件。请解压官方 2026-09-06 发布包，选择其中的 pikafish.nnue。", "Pikafish không dùng được tệp này. Hãy giải nén gói phát hành chính thức 2026-09-06 và chọn pikafish.nnue.");
    add("请在引擎管理中导入皮卡鱼权重", "Hãy nhập trọng số Pikafish trong Quản lý engine");
    add("未知图片", "Ảnh không xác định");
    add("只读图片", "Ảnh chỉ đọc");
    add("识字模型缺少棋子字形", "Mô hình nhận chữ thiếu hình dạng quân cờ");
    add("象棋棋盘", "Bàn cờ tướng");
    add("象棋局面", "Thế cờ tướng");
    add("红优", "Đỏ ưu");
    add("黑优", "Đen ưu");
    add("红劣", "Đỏ kém");
    add("黑劣", "Đen kém");
    add("%s局势图，向上表示我方占优，点按可跳转到棋步", "Biểu đồ thế trận %s, hướng lên là bên ta ưu thế, chạm để nhảy tới nước đi");
  }
}
