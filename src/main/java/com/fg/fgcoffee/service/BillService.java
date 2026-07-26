package com.fg.fgcoffee.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fg.fgcoffee.entity.Bill;
import com.fg.fgcoffee.entity.PastDish;
import com.fg.fgcoffee.entity.Menu;
import com.fg.fgcoffee.entity.Room;
import com.fg.fgcoffee.mapper.BillMapper;
import com.fg.fgcoffee.mapper.PastDishMapper;
import com.fg.fgcoffee.mapper.MenuMapper;
import com.fg.fgcoffee.mapper.RoomMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BillService {

    private static final Logger log = LoggerFactory.getLogger(BillService.class);

    @Autowired
    private BillMapper billMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired(required = false)
    private PastDishMapper pastDishMapper;

    @Autowired(required = false)
    private MenuMapper menuMapper;

    public Bill save(Integer seatid, BigDecimal accountsReceivable, BigDecimal actualRevenue) {
        Bill bill = new Bill();
        bill.setSeatid(seatid);
        bill.setAccountsReceivable(accountsReceivable);
        bill.setActualRevenue(actualRevenue);
        bill.setDate(LocalDateTime.now());
        billMapper.insert(bill);
        log.info("Bill saved: id={}, seatid={}", bill.getId(), seatid);
        return bill;
    }

    public List<Map<String, Object>> listWithRoomNames() {
        List<Bill> bills = billMapper.selectList(
            new QueryWrapper<Bill>().orderByDesc("date")
        );

        Map<Integer, String> roomNameMap = buildRoomNameMap();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        List<Map<String, Object>> list = new ArrayList<>();
        for (Bill bill : bills) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", bill.getId());
            item.put("seatid", bill.getSeatid());
            item.put("seatName", roomNameMap.getOrDefault(bill.getSeatid(), "座位#" + bill.getSeatid()));
            item.put("accountsReceivable", bill.getAccountsReceivable());
            item.put("actualRevenue", bill.getActualRevenue());
            item.put("date", bill.getDate() != null ? bill.getDate().format(formatter) : "");
            list.add(item);
        }
        return list;
    }

    public List<Bill> listByDateRange(String range) {
        LocalDateTime startDate = null;
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        switch (range) {
            case "1m":
                startDate = LocalDateTime.now().minusMonths(1);
                break;
            case "6m":
                startDate = LocalDateTime.now().minusMonths(6);
                break;
            case "1y":
                startDate = LocalDateTime.now().minusYears(1);
                break;
        }

        if (startDate != null) {
            return billMapper.selectList(
                new QueryWrapper<Bill>().apply("date >= {0}", startDate.format(dtf))
            );
        } else {
            return billMapper.selectList(null);
        }
    }

    public String getExportSheetName(String range) {
        switch (range) {
            case "1m": return "近一个月账单";
            case "6m": return "近半年账单";
            case "1y": return "近一年账单";
            default:   return "账单记录";
        }
    }

    private Map<Integer, String> buildRoomNameMap() {
        Map<Integer, String> roomNameMap = new HashMap<>();
        List<Room> rooms = roomMapper.selectList(null);
        if (rooms != null) {
            for (Room r : rooms) {
                roomNameMap.put(r.getId(), r.getCategory());
            }
        }
        return roomNameMap;
    }

    /** 获取账单详情（通过 pastdish.bill_id 关联） */
    public Map<String, Object> getBillDetail(Integer billId) {
        Bill bill = billMapper.selectById(billId);
        if (bill == null) return null;

        Map<Integer, String> roomNameMap = buildRoomNameMap();
        Map<Integer, Menu> menuMap = new HashMap<>();
        if (menuMapper != null) {
            for (Menu m : menuMapper.selectList(null)) menuMap.put(m.getId(), m);
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        Map<String, Object> result = new HashMap<>();
        result.put("id", bill.getId());
        result.put("seatid", bill.getSeatid());
        result.put("seatName", roomNameMap.getOrDefault(bill.getSeatid(), "座位#" + bill.getSeatid()));
        result.put("accountsReceivable", bill.getAccountsReceivable());
        result.put("actualRevenue", bill.getActualRevenue());
        result.put("date", bill.getDate() != null ? bill.getDate().format(formatter) : "");

        result.put("items", getDishItemsByBillId(billId, menuMap));
        return result;
    }

    /** 通过 bill_id 查询菜品详情 */
    private List<Map<String, Object>> getDishItemsByBillId(Integer billId, Map<Integer, Menu> menuMap) {
        List<Map<String, Object>> items = new ArrayList<>();
        if (pastDishMapper == null) return items;
        QueryWrapper<PastDish> dishWrapper = new QueryWrapper<>();
        dishWrapper.eq("bill_id", billId);
        return buildDishItems(pastDishMapper.selectList(dishWrapper), menuMap);
    }

    /** 将 PastDish 列表转换为前端需要的 Map 结构 */
    private List<Map<String, Object>> buildDishItems(List<PastDish> pastDishes, Map<Integer, Menu> menuMap) {
        List<Map<String, Object>> items = new ArrayList<>();
        for (PastDish d : pastDishes) {
            Menu menu = menuMap.get(d.getDishid());
            Map<String, Object> item = new HashMap<>();
            item.put("id", d.getId());
            item.put("dishid", d.getDishid());
            item.put("dishname", menu != null ? menu.getName() : ("菜品#" + d.getDishid()));
            item.put("dishprice", d.getDishprice());
            item.put("dishsum", d.getDishsum());
            item.put("isSpecial", menu != null && menu.getStatus() != null && menu.getStatus() == 0);
            item.put("subtotal", d.getDishprice().multiply(BigDecimal.valueOf(d.getDishsum())));
            items.add(item);
        }
        return items;
    }
}
