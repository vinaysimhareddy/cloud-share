import { useUser } from "@clerk/react";
import { useState } from "react";
import Navbar from "../components/navbar";
import SideMenu from "../components/SideMenu";

const DashboardLoyout = ({ children, activeMenu }) => {
    const { user } = useUser();
    const [isDesktopMenuOpen, setIsDesktopMenuOpen] = useState(true);
    return (
        <div>
            {/** Navbar component goes here */}
            <Navbar
                activeMenu={activeMenu}
                isDesktopMenuOpen={isDesktopMenuOpen}
                onToggleDesktopMenu={() => setIsDesktopMenuOpen((isOpen) => !isOpen)}
            />
            {user && (
                <div className="flex">
                    <div className={`${isDesktopMenuOpen ? "" : "min-[1081px]:hidden"} max-[1080px]:hidden`}>
                        {/** side menu goes here */}
                        <SideMenu activeMenu={activeMenu} />
                    </div>
                    <div className="grow max-5">{children}</div>
                </div>
            )}

        </div>
    )
}

export default DashboardLoyout;