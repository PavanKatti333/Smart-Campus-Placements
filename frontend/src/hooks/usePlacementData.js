import {records} from "./records";
import { useState, useEffect, useCallback } from "react";
import api from "../services/api";

export function usePlacementData(isAuthenticated, role, user, toastError) {
  const [loadingData, setLoadingData] = useState(false);
  const [jobs, setJobs] = useState([]);
  const [companies, setCompanies] = useState([]);
  const [applications, setApplications] = useState([]);
  const [interviews, setInterviews] = useState([]);
  const [offers, setOffers] = useState([]);
  const [students, setStudents] = useState([]);

  const loadPlatformData = useCallback(async () => {
    if (!isAuthenticated) { setStudents([]); setJobs([]); setCompanies([]); setApplications([]); setInterviews([]); setOffers([]); return; }

    setLoadingData(true);
    try {
      if (role === "STUDENT" && user?.id) {
        const [jobsData, appsData, interviewsData, offersData] = await Promise.all([
          api.getJobs(),
          api.getApplicationsByStudentId(user.id),
          api.getInterviewsByStudentId(user.id),
          api.getOffersByStudentId(user.id),
        ]);

        const [drives, candidates, rounds, letters] = records(jobsData, appsData, interviewsData, offersData, [user], []);
        setJobs(drives);
        setApplications(candidates);
        setInterviews(rounds);
        setOffers(letters);
      } else if (role === "ADMIN" || role === "RECRUITER") {
        const [jobsData, compData, appsData, interviewsData, offersData, studentsData] =
          await Promise.all([
            api.getJobs(),
            api.getCompanies(),
            api.getApplications(),
            api.getInterviews(),
            api.getOffers(),
            api.getStudents(),
          ]);

        const [drives, candidates, rounds, letters] = records(jobsData, appsData, interviewsData, offersData, studentsData, compData);
        setJobs(drives);
        setApplications(candidates);
        setInterviews(rounds);
        setOffers(letters);
        setCompanies(compData);
        setStudents(Array.isArray(studentsData) ? studentsData : []);
      }
    } catch (err) {
      console.error("Error loading platform data:", err);
      if (toastError) {
        toastError("Failed to synchronize campus placement data.");
      }
    } finally {
      setLoadingData(false);
    }
  }, [isAuthenticated, role, user?.id, toastError]);

  useEffect(() => {
    loadPlatformData();
  }, [loadPlatformData]);

  return {
    loadingData,
    jobs,
    setJobs,
    companies,
    setCompanies,
    applications,
    setApplications,
    interviews,
    setInterviews,
    offers,
    setOffers,
    students,
    setStudents,
    refreshData: loadPlatformData,
  };
}
