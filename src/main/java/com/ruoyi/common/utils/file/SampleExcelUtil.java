package com.ruoyi.common.utils.file;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.project.upload.uploadFiles.mapper.UploadedFilesMapper;
import com.ruoyi.project.view.anaSample.mapper.SampleAnaRelationMapper;
import com.ruoyi.project.view.sample.domain.VProjectExperimentSample;
import com.ruoyi.project.view.seqSample.mapper.SampleSeqRelationMapper;
import com.ruoyi.project.view.seqSample.service.ISampleSeqRelationService;

import java.io.*;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import javax.annotation.PostConstruct;

@Component
public class SampleExcelUtil {
	
    @Autowired
    private SampleAnaRelationMapper sampleAnaRelationMapper;
    
    @Autowired
    private UploadedFilesMapper uploadedFilesMapper;
    
    @Autowired
    private SampleSeqRelationMapper sampleSeqRelationMapper;
    
    private static SampleExcelUtil instance;
    
    @PostConstruct
    private void init() {
        instance = this;
    }
    
//    private static final String[] HEADERS = {
//        "SampleID", "R1LocationPath", "R2LocationPath",
//        "SampleName", "SampleGroup", "SampleGenus",
//        "Status", "Exclude", "LastOpTimestamp"
//    };
    private static final String[] HEADERS = {
    		"SampleID", "R1LocationPath", "R2LocationPath",
    		"SampleName", "SampleGroup", "SampleGenus",
    		"DownGroup","sequencingPlatform","sequencingType",
    		"LastOpTimestamp"
    };
    
    // 列索引常量
    private static final int SAMPLE_ID_COL = 0;
    private static final int R1_PATH_COL = 1;
    private static final int R2_PATH_COL = 2;
    private static final int SAMPLE_NAME_COL = 3;
    private static final int GROUP_COL = 4;
    private static final int GENUS_COL = 5;
//    private static final int STATUS_COL = 6;
//    private static final int EXCLUDE_COL = 7;
    private static final int DOWNGROUP_COL = 6;
    private static final int SEQUENCINGPLATFORM_COL = 7;
    private static final int SEQUENCINGTYPE_COL = 8;
    private static final int TIMESTAMP_COL = 9;

    // 日期格式样式缓存
//    private static CellStyle dateCellStyle;

//    public static void handleInsertOrUpdate(List<VProjectExperimentSample> samples,
//                                           String filePath,
//                                           String rootDir,
//                                           boolean isDeleteOperation) {
//        try {
//            ensureFileDirectory(filePath);
//            Workbook workbook = loadOrCreateWorkbook(filePath);
//            Sheet sheet = getOrCreateSheet(workbook);
//            
//            for (VProjectExperimentSample sample : samples) {
//                String sampleId = sample.getSampleNo().toString();
//                Row row = findRowBySampleId(sheet, sampleId);
//                
//                if (isDeleteOperation) {
//                    handleDelete(row, workbook);
//                } else {
//                    handleInsertOrUpdate(sample, row, sheet, rootDir, workbook);
//                }
//            }
//            
//            saveWorkbook(workbook, filePath);
//        } catch (IOException e) {
//            throw new RuntimeException("Excel操作失败: " + e.getMessage(), e);
//        }
//    }
    public static void handleInsertOrUpdate(List<VProjectExperimentSample> samples,
            String filePath,
            String rootDir,
            boolean isDeleteOperation) {
			System.out.println("\n==== Excel工具类开始处理 ====");
			System.out.println("操作模式: " + (isDeleteOperation ? "删除" : "新增/更新"));
			System.out.println("传入样本数量: " + samples.size());
			System.out.println("目标文件路径: " + filePath);
			
			try {
			System.out.println("准备加载/创建工作簿...");
			Workbook workbook = loadOrCreateWorkbook(filePath);
			System.out.println("工作簿加载完成 | Sheets数量: " + workbook.getNumberOfSheets());
			
			Sheet sheet = getOrCreateSheet(workbook);
			System.out.println("使用Sheet: " + sheet.getSheetName());
			
			if (samples.isEmpty()) {
			System.out.println("警告：传入样本列表为空，无操作");
			} else {
			for (VProjectExperimentSample sample : samples) {
			String sampleId = sample.getSampleSeqNo().toString();
			System.out.println("\n--- 处理样本ID: " + sampleId + " ---");
			
			System.out.println("开始查找匹配行...");
			Row row = findRowBySampleId(sheet, sampleId);
			System.out.println("查找结果: " + (row != null ? "找到行号" + row.getRowNum() : "未找到"));
			
			if (isDeleteOperation) {
			System.out.println("进入删除处理流程");
			handleDelete(row, workbook);
			} else {
			System.out.println("进入新增/更新流程");
			handleInsertOrUpdate(sample, row, sheet, rootDir, workbook);
			}
			}
			}
			
			System.out.println("保存工作簿...");
			saveWorkbook(workbook, filePath);
			System.out.println("文件保存成功");
			} catch (IOException e) {
			System.out.println("!! 文件操作异常 !!");
			e.printStackTrace();
			throw new RuntimeException("Excel操作失败: " + e.getMessage(), e);
			}
			System.out.println("==== 工具类处理结束 ====\n");
			}

    private static void ensureFileDirectory(String filePath) {
        File file = new File(filePath);
        File parentDir = file.getParentFile();
        if (!parentDir.exists()) {
            parentDir.mkdirs();
        }
    }

    private static Workbook loadOrCreateWorkbook(String filePath) throws IOException {
        File file = new File(filePath);
        if (file.exists()) {
            return new XSSFWorkbook(new FileInputStream(file));
        }
        return new XSSFWorkbook();
    }

    private static Sheet getOrCreateSheet(Workbook workbook) {
        Sheet sheet = workbook.getSheet("Sample Data");
        if (sheet == null) {
            sheet = workbook.createSheet("Sample Data");
            createHeaderRow(sheet);
        }
        return sheet;
    }

    private static void createHeaderRow(Sheet sheet) {
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < HEADERS.length; i++) {
            headerRow.createCell(i).setCellValue(HEADERS[i]);
        }
    }

//    private static Row findRowBySampleId(Sheet sheet, String sampleId) {
//        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
//            Row row = sheet.getRow(i);
//            if (row != null) {
//                Cell cell = row.getCell(SAMPLE_ID_COL);
//                if (cell != null && sampleId.equals(cell.getStringCellValue())) {
//                    return row;
//                }
//            }
//        }
//        return null;
//    }
    private static Row findRowBySampleId(Sheet sheet, String sampleId) {
        System.out.println("  > 在Sheet[" + sheet.getSheetName() + "]中查找样本ID: " + sampleId);
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row != null) {
                Cell cell = row.getCell(SAMPLE_ID_COL);
                if (cell != null) {
                    String cellValue = cell.getStringCellValue();
                    System.out.println("    - 检查行" + i + " | 单元格值: " + cellValue);
                    if (sampleId.equals(cellValue)) {
                        System.out.println("    ! 匹配成功");
                        return row;
                    }
                }
            }
        }
        System.out.println("  ! 未找到匹配行");
        return null;
    }

    private static void handleInsertOrUpdate(VProjectExperimentSample sample,
                                            Row existingRow,
                                            Sheet sheet,
                                            String rootDir,
                                            Workbook workbook) {
        if (existingRow == null) {
            addNewRow(sheet, sample, rootDir, workbook);
        } else {
            updateExistingRow(existingRow, false, workbook);
        }
    }

    private static void addNewRow(Sheet sheet, 
                                VProjectExperimentSample sample, 
                                String rootDir,
                                Workbook workbook) {
        int rowNum = sheet.getLastRowNum() + 1;
        Row row = sheet.createRow(rowNum);
        
        // 填充基础数据
        row.createCell(SAMPLE_ID_COL).setCellValue(sample.getSampleSeqNo().toString());
//        row.createCell(R1_PATH_COL).setCellValue(getFilePath(sample.getR1SystemName(), rootDir));
//        row.createCell(R2_PATH_COL).setCellValue(getFilePath(sample.getR2SystemName(), rootDir));
        row.createCell(R1_PATH_COL).setCellValue(getFilePathByNo(sample.getSampleNo(), sample.getSampleSeqNo(),"_R1"));
        row.createCell(R2_PATH_COL).setCellValue(getFilePathByNo(sample.getSampleNo(), sample.getSampleSeqNo(),"_R2"));
        row.createCell(SAMPLE_NAME_COL).setCellValue(sample.getSampleName());
        row.createCell(GROUP_COL).setCellValue(sample.getSampleGroup());
        row.createCell(GENUS_COL).setCellValue(sample.getSampleGenus());
        row.createCell(SEQUENCINGPLATFORM_COL).setCellValue(sample.getSequencingPlatform());
        row.createCell(SEQUENCINGTYPE_COL).setCellValue(sample.getSequencingType());
        
//        // 初始化状态字段
//        row.createCell(STATUS_COL).setCellValue("000_00_0");
//        
//        // 使用布尔值设置Exclude列
//        Cell excludeCell = row.createCell(EXCLUDE_COL);
//        excludeCell.setCellValue(false);
        
        // 设置日期格式
        Cell timestampCell = row.createCell(TIMESTAMP_COL);
        timestampCell.setCellValue(new Date());
        applyDateTimeStyle(timestampCell, workbook);
    }

    private static String getFilePathByNo(Long sampleNo, Long sampleSeqNo, String fileType) {
    	Long sequencingNo = instance.sampleSeqRelationMapper.selectSampleSeqRelationBySampleSeqNo(sampleSeqNo).getSequencingNo();
    	String filepath = instance.uploadedFilesMapper.selectUploadedFilesBysampleNoR12(sampleNo.toString(), fileType, sequencingNo.toString());
		return filepath;
	}
    

	private static void updateExistingRow(Row row, 
                                         boolean exclude,
                                         Workbook workbook) {
        // 确保单元格存在
//        Cell excludeCell = row.getCell(EXCLUDE_COL, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//        excludeCell.setCellValue(exclude);
        
        Cell timestampCell = row.getCell(TIMESTAMP_COL, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        timestampCell.setCellValue(new Date());
        applyDateTimeStyle(timestampCell, workbook);
    }

    private static void handleDelete(Row row, Workbook workbook) {
        System.out.println("==== 开始处理行删除操作 ====");
        try {
            if (row != null && row.getSheet() != null) {
                Sheet sheet = row.getSheet();
                int rowIndex = row.getRowNum();
                
                // 打印调试信息
                System.out.printf("[DEBUG] 删除行号: %d | Sheet名称: %s%n", 
                    rowIndex, sheet.getSheetName());
                System.out.printf("[DEBUG] 工作簿哈希: %d | Sheet哈希: %d%n",
                    workbook.hashCode(), sheet.hashCode());
                
                // 执行行删除操作（物理删除）
                sheet.removeRow(row);  // 逻辑删除
                if (rowIndex < sheet.getLastRowNum()) {
                    // 移动后续行填补空缺（参数说明：起始行，结束行，移动偏移量）
                    sheet.shiftRows(rowIndex + 1, sheet.getLastRowNum(), -1); 
                    System.out.printf("[INFO] 已移动 %d 行数据上移%n", 
                        sheet.getLastRowNum() - rowIndex);
                }
                
                // 验证删除结果
                Row verifyRow = sheet.getRow(rowIndex);
                System.out.printf("[CHECK] 行删除验证结果: %s%n", 
                    (verifyRow == null) ? "成功" : "失败");
            } else {
                String warnMsg = String.format("[WARN] 无效行对象: %s | 工作簿状态: %s",
                    (row == null) ? "null" : "no-sheet",
                    (workbook == null) ? "null" : "valid");
                System.out.println(warnMsg);
            }
        } catch (Exception e) {
            System.out.println("[ERROR] 删除操作异常:");
            e.printStackTrace();
            // 记录工作簿状态
            System.out.printf("[DUMP] 工作簿结构: %s%n", 
                (workbook != null) ? workbook.getNumberOfSheets() + " sheets" : "null");
        }
        System.out.println("==== 行删除操作完成 ====\n");
    }
    
    
    
//    private static void handleDelete(Row row, Workbook workbook) {
//        System.out.println("==== 开始处理删除操作 ====");
//        try {
//            if (row != null) {
//                // 1. 打印行基本信息
//                System.out.printf("[DEBUG] 处理行号: %d | 所在Sheet: %s%n", 
//                    row.getRowNum(), row.getSheet().getSheetName());
//                
//                // 2. 处理Exclude列
//                Cell excludeCell = row.getCell(EXCLUDE_COL, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                System.out.printf("[DEBUG] 原始Exclude值: %s (类型: %s)%n", 
//                    excludeCell, excludeCell.getCellType());
//                
//                excludeCell.setCellValue(true);
//                System.out.println("[SUCCESS] Exclude列已设置为true");
//                
//                // 3. 处理时间戳列
//                Cell timestampCell = row.getCell(TIMESTAMP_COL, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//                System.out.printf("[DEBUG] 原始时间戳值: %s (类型: %s)%n", 
//                    timestampCell, timestampCell.getCellType());
//                
//                Date now = new Date();
//                timestampCell.setCellValue(now);
//                System.out.printf("[SUCCESS] 时间戳已更新: %s%n", now);
//                
//                // 4. 样式处理诊断
//                System.out.println("[DEBUG] Workbook哈希码: " + workbook.hashCode());
//                System.out.println("[DEBUG] 时间戳单元格样式前: " + timestampCell.getCellStyle());
//                
//                applyDateTimeStyle(timestampCell, workbook);
//                
//                System.out.println("[DEBUG] 时间戳单元格样式后: " + timestampCell.getCellStyle());
//                System.out.println("[DEBUG] 新样式数据格式: " + timestampCell.getCellStyle().getDataFormat());
//            } else {
//                System.out.println("[WARN] 未找到目标行");
//            }
//        } catch (Exception e) {
//            System.out.println("[ERROR] 处理删除操作时发生异常:");
//            e.printStackTrace();
//        }
//        System.out.println("==== 删除操作处理结束 ====\n");
//    }

//    private static void applyDateTimeStyle(Cell cell, Workbook workbook) {
//        if (dateCellStyle == null) {
//            dateCellStyle = workbook.createCellStyle();
//            CreationHelper createHelper = workbook.getCreationHelper();
//            dateCellStyle.setDataFormat(
//                createHelper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss")
//            );
//        }
//        cell.setCellStyle(dateCellStyle);
//    }
//    private static void applyDateTimeStyle(Cell cell, Workbook workbook) {
//        // 每次为当前Workbook创建新样式
//        CellStyle dateCellStyle = workbook.createCellStyle();
//        CreationHelper createHelper = workbook.getCreationHelper();
//        dateCellStyle.setDataFormat(
//            createHelper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss")
//        );
//        cell.setCellStyle(dateCellStyle);
//    }
    private static void applyDateTimeStyle(Cell cell, Workbook workbook) {
        System.out.println("==== 开始应用日期样式 ====");
        try {
            CellStyle dateCellStyle = workbook.createCellStyle();
            CreationHelper createHelper = workbook.getCreationHelper();
            
            short format = createHelper.createDataFormat().getFormat("yyyy-MM-dd HH:mm:ss");
            dateCellStyle.setDataFormat(format);
            
            System.out.printf("[DEBUG] 新创建样式哈希码: %d | 数据格式: %d%n", 
                dateCellStyle.hashCode(), format);
            
            cell.setCellStyle(dateCellStyle);
            System.out.println("[SUCCESS] 样式应用完成");
        } catch (Exception e) {
            System.out.println("[ERROR] 应用样式时发生异常:");
            e.printStackTrace();
        }
        System.out.println("==== 样式应用结束 ====\n");
    }

    private static String getFilePath(String fileName, String rootDir) {
        if (StringUtils.isBlank(fileName)) return "";
        String datePart = fileName.substring(0, 8);
        return Paths.get(rootDir, datePart, fileName).toString();
    }

    private static void saveWorkbook(Workbook workbook, String filePath) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(filePath)) {
            workbook.write(fos);
        }
    }
    public static void handleGroupUpdateDirect(String[] sampleIds, 
            String filePath,
            String groupName) {
			System.out.println("\n==== 开始分组更新 ====");
			System.out.printf("样本ID数量: %d | 新分组: %s%n", sampleIds.length, groupName);
			
			try (Workbook workbook = loadOrCreateWorkbook(filePath)) {
			Sheet sheet = getOrCreateSheet(workbook);
			
			// 获取列索引
			int downGroupColIndex = findColumnIndex(sheet, "DownGroup");
			if (downGroupColIndex == -1) {
			System.out.println("!! DownGroup列不存在 !!");
			return;
			}
			
			Arrays.stream(sampleIds)
			.forEach(sampleId -> {
			Row row = findRowBySampleId(sheet, sampleId);
			if (row != null) {
			updateDownGroupCell(row, downGroupColIndex, groupName);
			} else {
			System.out.printf("!! 未找到样本ID: %s 对应行!!%n", sampleId);
			}
			});
			
			saveWorkbook(workbook, filePath);
			System.out.println("分组更新完成");
			} catch (IOException e) {
			throw new RuntimeException("Excel更新失败: " + e.getMessage());
			}
			}
    private static int findColumnIndex(Sheet sheet, String headerName) {
        Row headerRow = sheet.getRow(0);
        for (Cell cell : headerRow) {
            if (cell.getStringCellValue().equalsIgnoreCase(headerName)) {
                return cell.getColumnIndex();
            }
        }
        return -1;
    }
    
    private static void updateDownGroupCell(Row row, int colIndex, String value) {
        Cell cell = row.getCell(colIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
        cell.setCellValue(value);
        System.out.printf("更新样本 %s 的DownGroup列为 %s%n", 
            row.getCell(SAMPLE_ID_COL).getStringCellValue(), value);
    }

    public void generateTempExcelFile(List<VProjectExperimentSample> samples,
            String filePath,
            String rootDir,
            Long analysisNo) {
		System.out.println("\n==== 开始生成临时Excel文件 ====");
		System.out.println("目标路径: " + filePath);
		System.out.println("样本数量: " + samples.size());
		try (Workbook workbook = new XSSFWorkbook()) {
		// 1. 创建新Sheet
		Sheet sheet = workbook.createSheet("Samples");
		createHeaderRow(sheet);
		
		// 2. 填充数据
		int rowNum = 1;
		for (VProjectExperimentSample sample : samples) {
		Row row = sheet.createRow(rowNum++);
		populateRowData(row, sample, rootDir, workbook, analysisNo);
		}
		
		// 3. 自动调整列宽
		autoSizeColumns(sheet);
		
		// 4. 保存文件
		try (FileOutputStream fos = new FileOutputStream(filePath)) {
		workbook.write(fos);
		System.out.println("文件生成成功: " + filePath);
		}
		} catch (IOException e) {
		System.err.println("文件生成失败: " + e.getMessage());
		throw new RuntimeException("Excel生成异常", e);
		}
		}
		
		private void populateRowData(Row row,
		       VProjectExperimentSample sample,
		       String rootDir,
		       Workbook workbook,
		       Long analysisNo) {
		// 基础字段
		row.createCell(SAMPLE_ID_COL).setCellValue(sample.getSampleSeqNo().toString());
//		row.createCell(R1_PATH_COL).setCellValue(getFilePath(sample.getR1SystemName(), rootDir));
//		row.createCell(R2_PATH_COL).setCellValue(getFilePath(sample.getR2SystemName(), rootDir));
        row.createCell(R1_PATH_COL).setCellValue(getFilePathByNo(sample.getSampleNo(), sample.getSampleSeqNo(),"_R1"));
        row.createCell(R2_PATH_COL).setCellValue(getFilePathByNo(sample.getSampleNo(), sample.getSampleSeqNo(),"_R2"));
		
		// 样本信息
		row.createCell(SAMPLE_NAME_COL).setCellValue(sample.getSampleName());
		row.createCell(GROUP_COL).setCellValue(sample.getSampleGroup());
		row.createCell(GENUS_COL).setCellValue(sample.getSampleGenus());
		
		// 测序信息
        String downGroup = sample.getDownGroup();
        if (StringUtils.isBlank(downGroup)) {
            downGroup = sampleAnaRelationMapper.selectDownGroupBySampleAnaNoAndAnalysisNo(
                sample.getSampleSeqNo(), 
                analysisNo
            );
        }
        row.createCell(DOWNGROUP_COL).setCellValue(StringUtils.defaultString(downGroup));
		row.createCell(SEQUENCINGPLATFORM_COL).setCellValue(sample.getSequencingPlatform());
		row.createCell(SEQUENCINGTYPE_COL).setCellValue(sample.getSequencingType());
		
		// 时间戳
		Cell timestampCell = row.createCell(TIMESTAMP_COL);
		timestampCell.setCellValue(new Date());
		applyDateTimeStyle(timestampCell, workbook);
		}
		
		private static void autoSizeColumns(Sheet sheet) {
		for (int i = 0; i < HEADERS.length; i++) {
		sheet.autoSizeColumn(i);
		// 设置最小宽度
		if (sheet.getColumnWidth(i) < 3000) {
		sheet.setColumnWidth(i, 3000);
		}
		}
		}
}