import {connect} from "react-redux";
import {setStoreError, setStoreAssistantInformation} from "../../../redux/actions";
import {ContainerAssistantPage} from "./ContainerAssistantPage";

const mapStateToProps = state => ({
  userInformation: state.info.userInformation,
  userDetails: state.info.userDetails,
  error: state.error,
});

const mapDispatchToProps = dispatch => ({
  setStoreUserInformation: userInformation => dispatch(setStoreAssistantInformation(userInformation)),
  setStoreError: error => dispatch(setStoreError(error)),
});

export default connect(mapStateToProps, mapDispatchToProps)(ContainerAssistantPage);