// Join the flat REST response fields by primary key for the dashboard components.
export function records(jobs, applications, interviews, offers, students = [], companies = []) {
  const byId = rows => new Map(rows.map(row => [row.id,row]));
  const companyMap = byId(companies), studentMap = byId(students);
  const jobsView = jobs.map(j => ({
    ...j, maxBacklogs:j.maximumBacklogs,
    company:companyMap.get(j.companyId) || {id:j.companyId,companyName:j.companyName,location:j.companyLocation}
  }));
  const jobMap = byId(jobsView);
  const apps = applications.map(a => ({
    ...a, job:jobMap.get(a.jobId),
    student:studentMap.get(a.studentId) || {id:a.studentId,name:a.studentName,email:a.studentEmail,
      branch:a.studentBranch,cgpa:a.studentCgpa,backlogs:a.studentBacklogs}
  }));
  const appMap = byId(apps);
  const link = item => ({...item, application:appMap.get(item.applicationId)});
  return [jobsView,apps,interviews.map(link),offers.map(link)];
}
