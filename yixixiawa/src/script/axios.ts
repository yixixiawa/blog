import axios, { AxiosInstance } from 'axios';

// Create an Axios instance with a base URL
const apiClient: AxiosInstance = axios.create({
    baseURL: 'http://127.0.0.1:8080',
    headers: {
        'Content-Type': 'application/json',
    },
});

// Define TypeScript interfaces for request data
interface ContentData {
    data: string;
    title: string;
    content: string;
}

interface UserData {
    username: string;
    password: string;
}

// Function to get content data
const getContentData = () => {
    return apiClient.get('/content/getData');
};

// Function to post content data
const postContentData = (data: ContentData) => {
    return apiClient.post('/content/postData', data);
};

// Function to login
const login = (data: UserData) => {
    return apiClient.post('/user/login', data);
};

// Function to register
const register = (data: UserData) => {
    return apiClient.post('/user/register', data);
};

export { getContentData, postContentData, login, register };