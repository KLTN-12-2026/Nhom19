package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.entity.AuditLog;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.*;
import org.springframework.stereotype.Component;

@Component
public class AuditExcelWriter {
    private static final DateTimeFormatter TIME=DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss").withZone(AuditLogService.ZONE);
    private final AuditLogService audit;
    public AuditExcelWriter(AuditLogService audit){this.audit=audit;}
    public byte[] write(List<AuditLog> logs){
        var details=new ArrayList<List<String>>();
        details.add(List.of("Thời gian (giờ Việt Nam)","Người thực hiện","Tên đăng nhập","Vai trò","Nhóm chức năng","Hành động","Đối tượng","Thiết bị","Chủ sở hữu","Nội dung","Trước thay đổi","Sau thay đổi","Kết quả"));
        for(var l:logs)details.add(Arrays.asList(TIME.format(l.getOccurredAt()),l.getActorName(),l.getActorUsername(),role(l.getActorRole()),category(l.getCategory()),l.getAction(),l.getEntityName(),l.getDeviceName(),l.getOwnerName(),l.getSummary(),text(audit.decode(l.getBeforeValues())),text(audit.decode(l.getAfterValues())),"Thành công"));
        var summary=new ArrayList<List<String>>();summary.add(List.of("Yêu cầu","Thiết bị","Chủ sở hữu","Kỹ thuật viên","Trạng thái tại lần ghi nhận cuối","Số hoạt động","Ghi nhận đầu tiên","Ghi nhận cuối cùng"));
        var groups=new LinkedHashMap<Long,List<AuditLog>>();
        for(var l:logs)if("REQUEST".equals(l.getCategory()))groups.computeIfAbsent(l.getEntityId(),ignored->new ArrayList<>()).add(l);
        for(var group:groups.values()){
            var newest=group.stream().max(Comparator.comparing(AuditLog::getOccurredAt).thenComparing(AuditLog::getId)).orElseThrow();
            var earliest=group.stream().min(Comparator.comparing(AuditLog::getOccurredAt)).orElseThrow();
            var values=audit.decode(newest.getAfterValues());
            summary.add(Arrays.asList(newest.getEntityName(),newest.getDeviceName(),newest.getOwnerName(),values.get("Kỹ thuật viên"),values.get("Trạng thái"),String.valueOf(group.size()),TIME.format(earliest.getOccurredAt()),TIME.format(newest.getOccurredAt())));
        }
        try(var output=new ByteArrayOutputStream();var zip=new ZipOutputStream(output,StandardCharsets.UTF_8)){
            put(zip,"[Content_Types].xml","<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"><Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/><Default Extension=\"xml\" ContentType=\"application/xml\"/><Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/><Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/><Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/><Override PartName=\"/xl/worksheets/sheet2.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/></Types>");
            put(zip,"_rels/.rels","<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/></Relationships>");
            put(zip,"xl/workbook.xml","<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\"><sheets><sheet name=\"Tổng hợp yêu cầu\" sheetId=\"1\" r:id=\"rId1\"/><sheet name=\"Lịch sử chi tiết\" sheetId=\"2\" r:id=\"rId2\"/></sheets></workbook>");
            put(zip,"xl/_rels/workbook.xml.rels","<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\"><Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/><Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet2.xml\"/><Relationship Id=\"rId3\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/></Relationships>");
            put(zip,"xl/styles.xml","<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font><font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font></fonts><fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill><fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF244B87\"/><bgColor indexed=\"64\"/></patternFill></fill></fills><borders count=\"1\"><border/></borders><cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs><cellXfs count=\"2\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"><alignment vertical=\"top\" wrapText=\"1\"/></xf><xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"><alignment vertical=\"center\" wrapText=\"1\"/></xf></cellXfs><cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles></styleSheet>");
            sheet(zip,"xl/worksheets/sheet1.xml",summary);sheet(zip,"xl/worksheets/sheet2.xml",details);
            zip.finish();return output.toByteArray();
        }catch(IOException e){throw new UncheckedIOException(e);}
    }
    private void sheet(ZipOutputStream zip,String path,List<List<String>> rows)throws IOException{
        zip.putNextEntry(new ZipEntry(path));
        var writer=new OutputStreamWriter(zip,StandardCharsets.UTF_8);
        writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?><worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\"><sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews><cols><col min=\"1\" max=\""+rows.getFirst().size()+"\" width=\"28\" customWidth=\"1\"/></cols><sheetData>");
        for(int r=0;r<rows.size();r++){
            writer.write("<row r=\""+(r+1)+"\""+(r==0?" ht=\"32\" customHeight=\"1\"":"")+">");
            for(int c=0;c<rows.get(r).size();c++){
                String value=rows.get(r).get(c);if(value==null)value="";
                if(value.length()>32700)value=value.substring(0,32600)+"… (nội dung dài, xem đầy đủ trên hệ thống)";
                writer.write("<c r=\""+column(c)+(r+1)+"\" t=\"inlineStr\" s=\""+(r==0?1:0)+"\"><is><t xml:space=\"preserve\">"+xml(value)+"</t></is></c>");
            }writer.write("</row>");
        }
        writer.write("</sheetData><autoFilter ref=\"A1:"+column(rows.getFirst().size()-1)+rows.size()+"\"/></worksheet>");writer.flush();zip.closeEntry();
    }
    private String column(int value){String s="";for(int n=value+1;n>0;n=(n-1)/26)s=(char)('A'+(n-1)%26)+s;return s;}
    private void put(ZipOutputStream zip,String path,String data)throws IOException{zip.putNextEntry(new ZipEntry(path));zip.write(("<?xml version=\"1.0\" encoding=\"UTF-8\"?>"+data).getBytes(StandardCharsets.UTF_8));zip.closeEntry();}
    private String xml(String value){var s=new StringBuilder();value.codePoints().filter(c->c==9||c==10||c==13||c>=32&&c<=0xD7FF||c>=0xE000&&c<=0xFFFD||c>=0x10000&&c<=0x10FFFF).forEach(s::appendCodePoint);return s.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;");}
    private String text(Map<String,String> values){var s=new StringJoiner("\n");values.forEach((k,v)->s.add(k+": "+(v==null?"—":v)));return s.toString();}
    private String role(String role){return switch(role){case "ADMIN"->"Quản trị viên";case "USER"->"Người dùng";case "TECHNICIAN"->"Kỹ thuật viên";default->"Hệ thống";};}
    private String category(String category){return switch(category){case "ACCOUNT"->"Tài khoản";case "DEVICE"->"Thiết bị";case "SCHEDULE"->"Kế hoạch bảo trì";default->"Yêu cầu sửa chữa";};}
}
