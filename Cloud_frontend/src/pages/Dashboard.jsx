
import { useEffect } from "react";
import DashboardLoyout from "../layout/DashoardLayout";
import { useAuth } from "@clerk/react";

const Dashboard = () => {
    const { getToken } = useAuth();
    useEffect(() => {
        const displayToken = async () => {
            try {
                const token = await getToken();
                console.log("Clerk JWT:", token);
            } catch (error) {
                console.error("Failed to retrieve Clerk JWT:", error);
            }
        }
        displayToken();
    }, [getToken]);
    return (
        <DashboardLoyout activeMenu="Dashboard">
            <div>
                Dashboard Content
            </div>
        </DashboardLoyout>
    )
}
export default Dashboard;