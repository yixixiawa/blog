import apiClient from "./axios";

interface TagItem {
    id: number;
    TagName:  string;
    TagAlias: string;
}

const TagItem = {
    // 获取标签列表
    getTags() {
        return apiClient.get('/backside/tagdata').then(response => {
            console.log("Raw API response:", response);
            if (response.data && Array.isArray(response.data)) {
                // 直接处理标签数组
                return response.data.map(item => {
                    return item;
                });
            } else {
                throw new Error("Invalid API response format for tags.");
            }
        });   
    },
}

export default TagItem;