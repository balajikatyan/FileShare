
import axios from "axios";

const API = axios.create({
    baseURL: "http://localhost:8080/api/companies"
});

export const searchCompanies = async ({
                                          q = "",
                                          state = "",
                                          status = "",
                                          page = 0,
                                          size = 10
                                      }) => {
    const response = await API.get("/search", {
        params: {
            q,
            state,
            status,
            page,
            size
        }
    });

    return response.data;
};
export const getFilterOptions = async () => {
    const response = await API.get("/filters");
    return response.data;
};