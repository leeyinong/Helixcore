CREATE VIEW v_project_experiment_sample AS
SELECT
    pi.projectNo,
    pi.projectName,
    pi.contactName,
    pi.startDate,
    pi.endDate,
	pi.user_id,
	pi.dept_id,
    ei.experimentNo,
    ei.experimentName,
    ei.experimentDate,
	ei.SOP,
	ei.back,
    si.sampleNo,
    si.oldSampleName,
    si.sampleName,
    si.sampleFullname,
    si.sampleGroup,
    si.sampleGenus,
    si.sampleType,
    si.sampleNum,
    si.filename,
    si.remark,
    si.fileLocation,
    si.sequencingNo,
    si.i7INDEXNO,
    si.i7INDEXSequences,
    si.i5INDEXNO,
    si.i5INDEXSequences,
    si.experimentType
FROM
    sample_items si
INNER JOIN experiment_items ei ON si.experimentNo = ei.experimentNo
INNER JOIN project_items pi ON ei.projectNo = pi.projectNo;