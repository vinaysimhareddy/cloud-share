import { UserButton } from "@clerk/react";
import { Menu, X, Share2, Wallet } from "lucide-react";
import { useState } from "react";
import { Link } from "react-router-dom";
import SideMenu from "./SideMenu";
import CreditsDisplay from "./CreditsDisplay";

const Navbar = ({ activeMenu, isDesktopMenuOpen, onToggleDesktopMenu }) => {
    const [openSideMenu, setOpenSideMenu] = useState(false);
    return (
        <div className="flex items-center justify-between gap-5 bg-white border border-b border-gray-200/50 backdrop-blur-[2px] py-4 px-4 sm:px-7 sticky top-0 z-30">
            {/** left side -menu button and title */}
            <div className="flex items-center gap-5">
                <button
                    type="button"
                    onClick={() => {
                        setOpenSideMenu((isOpen) => !isOpen);
                        onToggleDesktopMenu();
                    }}
                    aria-label={isDesktopMenuOpen ? "Close navigation menu" : "Open navigation menu"}
                    aria-expanded={isDesktopMenuOpen}
                    className="block text-black hover:bg-gray-100 p-2 rounded transition-colors"
                >
                    <span className="hidden min-[1081px]:inline">
                        {isDesktopMenuOpen ? <X className="text-2xl" /> : <Menu className="text-2xl" />}
                    </span>
                    <span className="inline min-[1081px]:hidden">
                        {openSideMenu ? <X className="text-2xl" /> : <Menu className="text-2xl" />}
                    </span>
                </button>

                <div className="flex items-center gap-2">
                    <Share2 className="text-blue-600" />
                    <span className="text-lg font-medium text-black truncate">
                        Cloud Share
                    </span>
                </div>
            </div>

            {/** Right side - credits and user button */}

            <div className="flex items-center gap-4">
                <Link to="/subcriptions">
                    <CreditsDisplay credits={5} />
                </Link>
                <div className="relative">
                    <UserButton />
                </div>
            </div>



            {/** Collapsed side menu for smaller screens */}
            {openSideMenu && (
                <div className="fixed top-[73px] left-0 right-0 max-h-[calc(100vh-73px)] overflow-y-auto bg-white border-b border-gray-200 min-[1081px]:hidden z-20">
                    {/**side menu bar */}
                    <SideMenu activeMenu={activeMenu} />
                </div>

            )}
        </div>
    )
}
export default Navbar;