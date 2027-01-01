# 验证记录 · 交换机基础与VLAN（v2-net-route-01）

- 验证者：VE-net（独立验证，未参与写作）
- 日期：2027-01-01
- 阶段：独立求解 → 对照 answer / reference / explanation → 复核完成

## 独立求解摘要

- `qb-v2-net-route-01-01`：独立答案 A。VLAN 在二层隔离广播域，不同 VLAN 主机二层不能直接通信，必须经路由器或三层交换机等三层设备转发。B 错（二层不直接通）；C 错（同交换机不同 VLAN 属于不同广播域）；D 错（集线器不解决问题）。
- `qb-v2-net-route-01-02`：独立答案 B。跨交换机承载多个 VLAN 需两端配置 Trunk 并允许相应 VLAN 通过，帧通常带 VLAN 标签（如 IEEE 802.1Q）区分所属 VLAN。A 错（Access 端口只属一个 VLAN，不能承载多 VLAN）；C 错（Trunk 上除 Native VLAN 外通常带标签，并非发送前都去标签）；D 错（一条 Trunk 可承载多个 VLAN）。
- `qb-v2-net-route-01-03`：独立要点：(1) VLAN 在逻辑上把物理交换机划分为多个广播域，广播帧只在所属 VLAN 内泛洪，缩小广播影响范围，并便于按部门隔离与灵活管理；划分后每个 VLAN 是一个独立广播域（不划分时整台交换机为一个广播域）。(2) Access 端口通常只属于一个 VLAN，连接终端主机，收发该 VLAN 的帧一般不带标签；Trunk 端口可承载多个 VLAN，通常连接交换机/路由器等设备，用 VLAN 标签区分不同 VLAN 的帧（Native VLAN 除外）。(3) 市场部与财务部跨 VLAN 通信需要三层设备/功能：路由器（单臂路由/子接口）或三层交换机的 VLAN 虚接口（SVI）完成 VLAN 间路由；可用 ACL 控制互访。(4) 两台交换机互联端口两端均配置为 Trunk，允许 VLAN 10 和 VLAN 20 通过；两端 Native VLAN、封装类型与允许列表应一致/匹配，链路两端均需配置，及时修剪不需要的 VLAN，避免把 Trunk 误配为 Access 造成 VLAN 不通。
- `qb-v2-net-route-01-04`：独立答案 AB。A 正确（VLAN 逻辑划分广播域，缩小广播范围）；B 正确（Access 单 VLAN、接终端、通常无标签）；C 错（不同 VLAN 默认二层隔离）；D 错（VLAN 是二层技术，不会自动分配 IP 或自动实现 VLAN 间路由）。

## 对照结果

- `qb-v2-net-route-01-01`：verified。bank 答案 A，与独立答案一致；解析正确说明 VLAN 二层隔离需三层设备，B/C/D 错因（二层直通、广播域混淆、集线器）准确。
- `qb-v2-net-route-01-02`：verified。bank 答案 B，与独立答案一致；解析正确说明 Trunk 多 VLAN 与 VLAN 标签区分，A（Access 单 VLAN）、C（Trunk 需保留标签）、D（Trunk 可承载多 VLAN）均错误，唯一正确。
- `qb-v2-net-route-01-03`：verified。`reference` 覆盖四问：VLAN 作用与广播域变化、Access/Trunk 区别、跨 VLAN 需路由器/三层交换机、互联端口配 Trunk 并允许 VLAN 10/20 及两端封装/允许列表/本征 VLAN 一致；评分要点分问可操作（合计 6 分），与独立要点一致，接受等价表述。
- `qb-v2-net-route-01-04`：verified。bank 答案 AB，与独立答案一致；题干含“（多选）”，4 个选项、2 个正确项；解析说明 A/B 正确，C（不同 VLAN 默认隔离）、D（VLAN 是二层技术，不自动分配 IP/路由）错误，无漏选/多选。
- 格式与范围：ID、题型/难度基线、答案目标 A/B/AB 均符合规范；全部原创；未发现外链、图片、品牌、隐私、占位符、代码围栏、`§` 或禁用选项；范围限于交换机基础与 VLAN，使用通用 Access/Trunk 概念，无厂商专属命令，难度匹配。

结论：通过。硬伤：无。可选建议：0。

## 修复与复核

无需修复；bank 未改动，本次仅写入验证记录。
